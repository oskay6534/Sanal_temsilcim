package com.sanaltemsilcim.gorev3_interaction.poll.service;

import com.sanaltemsilcim.gorev3_interaction.common.BadRequestException;
import com.sanaltemsilcim.gorev3_interaction.common.BusinessRuleException;
import com.sanaltemsilcim.gorev3_interaction.common.ResourceNotFoundException;
import com.sanaltemsilcim.gorev3_interaction.common.academic.AcademicLookup;
import com.sanaltemsilcim.gorev3_interaction.poll.dto.CreatePollRequest;
import com.sanaltemsilcim.gorev3_interaction.poll.dto.EligibilityResponse;
import com.sanaltemsilcim.gorev3_interaction.poll.dto.PollResponse;
import com.sanaltemsilcim.gorev3_interaction.poll.dto.PollResultResponse;
import com.sanaltemsilcim.gorev3_interaction.poll.dto.PollResultResponse.OptionResult;
import com.sanaltemsilcim.gorev3_interaction.poll.dto.VoteRequest;
import com.sanaltemsilcim.gorev3_interaction.poll.eligibility.PollEligibilityChain;
import com.sanaltemsilcim.gorev3_interaction.poll.eligibility.VoteContext;
import com.sanaltemsilcim.gorev3_interaction.poll.entity.Poll;
import com.sanaltemsilcim.gorev3_interaction.poll.entity.PollOption;
import com.sanaltemsilcim.gorev3_interaction.poll.entity.PollVote;
import com.sanaltemsilcim.gorev3_interaction.poll.repository.PollOptionRepository;
import com.sanaltemsilcim.gorev3_interaction.poll.repository.PollRepository;
import com.sanaltemsilcim.gorev3_interaction.poll.repository.PollVoteRepository;
import com.sanaltemsilcim.gorev3_interaction.poll.repository.PollVoteRepository.OptionVoteCount;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class PollService {

    private final PollRepository pollRepository;
    private final PollOptionRepository pollOptionRepository;
    private final PollVoteRepository pollVoteRepository;
    private final PollEligibilityChain eligibilityChain;
    private final AcademicLookup academicLookup;

    @Transactional
    public PollResponse createPoll(CreatePollRequest request) {
        List<String> optionTexts = new ArrayList<>();
        Set<String> uniqueOptions = new HashSet<>();
        for (String option : request.getOptions()) {
            String text = option.trim();
            String normalizedText = text.toLowerCase(Locale.ROOT);
            if (!uniqueOptions.add(normalizedText)) {
                throw new BadRequestException("Anket seçenekleri birbirinden farklı olmalıdır.");
            }
            optionTexts.add(text);
        }
        if (!academicLookup.courseExists(request.getAcilanDersId())) {
            throw new ResourceNotFoundException("Açılan ders", request.getAcilanDersId());
        }
        if (!academicLookup.isInstructorOrAdmin(
                request.getCreatedBy(), request.getAcilanDersId())) {
            throw new BusinessRuleException(
                    "NOT_AUTHORIZED",
                    "Anketi yalnızca dersin akademisyeni veya yönetici oluşturabilir.");
        }

        Poll poll =
                new Poll(
                        request.getAcilanDersId(),
                        request.getQuestion().trim(),
                        request.getDescription(),
                        request.getCreatedBy(),
                        request.getExpiresAt());
        for (String option : optionTexts) {
            poll.addOption(option);
        }

        Poll saved = pollRepository.save(poll);
        log.info("Anket oluşturuldu: id={}, createdBy={}", saved.getId(), saved.getCreatedBy());
        return PollResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public PollResponse getPoll(Long pollId) {
        return PollResponse.from(findPollWithOptions(pollId));
    }

    /**
     * Anketleri listeler.
     *
     * @param acilanDersId null ise tüm dersler
     * @param activeOnly true ise yalnızca süresi dolmamış anketler
     */
    @Transactional(readOnly = true)
    public List<PollResponse> listPolls(
            Long acilanDersId, boolean activeOnly, Long instructorId, Long studentId) {
        Instant now = Instant.now();
        List<Poll> polls;
        if (instructorId != null || studentId != null) {
            polls = pollRepository.findReadable(instructorId, studentId, activeOnly, now);
        } else if (activeOnly) {
            if (acilanDersId == null) {
                polls = pollRepository.findByExpiresAtAfterOrderByCreatedAtDesc(now);
            } else {
                polls =
                        pollRepository.findByAcilanDersIdAndExpiresAtAfterOrderByCreatedAtDesc(
                                acilanDersId, now);
            }
        } else {
            if (acilanDersId == null) {
                polls = pollRepository.findAllByOrderByCreatedAtDesc();
            } else {
                polls = pollRepository.findByAcilanDersIdOrderByCreatedAtDesc(acilanDersId);
            }
        }
        List<PollResponse> responses = new ArrayList<>();
        for (Poll poll : polls) {
            responses.add(PollResponse.from(poll));
        }
        return responses;
    }

    /**
     * Oy kullanır. Tüm şartlar (süre, aktif öğrenci, seçenek, çift oy) Chain of Responsibility
     * zincirinde denetlenir; şartlardan biri bozuksa kayıt yapılmaz ve PollEligibilityException
     * fırlar.
     */
    @Transactional
    public void vote(Long pollId, VoteRequest request) {
        Poll poll = lockPoll(pollId);

        // TASARIM KALIBI | Chain of Responsibility | Oy kaydedilmeden önce uygunluk zinciri
        // çalıştırılır.
        eligibilityChain.verify(
                new VoteContext(poll, request.getOptionId(), request.getVoterId(), Instant.now()));

        PollOption option = pollOptionRepository.getReferenceById(request.getOptionId());
        // saveAndFlush: eşzamanlı çift oy durumunda unique kısıt hemen devreye girer (409).
        pollVoteRepository.saveAndFlush(new PollVote(poll, option, request.getVoterId()));
        log.info(
                "Oy kullanıldı: pollId={}, optionId={}, voterId={}",
                pollId,
                request.getOptionId(),
                request.getVoterId());
    }

    /** Oy kullanmadan "bu kullanıcı ankete alınır mı?" sorusunu cevaplar. */
    @Transactional(readOnly = true)
    public EligibilityResponse checkEligibility(Long pollId, Long voterId, Long optionId) {
        Poll poll = findPoll(pollId);
        return eligibilityChain.evaluate(new VoteContext(poll, optionId, voterId, Instant.now()));
    }

    @Transactional(readOnly = true)
    public PollResultResponse getResults(Long pollId) {
        Poll poll = findPollWithOptions(pollId);

        Map<Long, Long> countsByOption = new HashMap<>();
        long total = 0;
        for (OptionVoteCount votes : pollVoteRepository.countVotesByOption(pollId)) {
            long count = votes.getVoteCount();
            countsByOption.put(votes.getOptionId(), count);
            total += count;
        }

        List<OptionResult> results = new ArrayList<>();
        for (PollOption option : poll.getOptions()) {
            long count = countsByOption.getOrDefault(option.getId(), 0L);
            double rate = percentage(count, total);
            results.add(new OptionResult(option.getId(), option.getText(), count, rate));
        }
        return new PollResultResponse(poll.getId(), poll.getQuestion(), total, results);
    }

    @Transactional
    public PollResponse closePoll(Long pollId) {
        Poll poll = lockPoll(pollId);
        poll.close();
        log.info("Anket kapatıldı: id={}", pollId);
        return PollResponse.from(poll);
    }

    private double percentage(long count, long total) {
        if (total == 0) {
            return 0.0;
        }
        return BigDecimal.valueOf(count * 100.0 / total)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private Poll lockPoll(Long pollId) {
        Poll poll = pollRepository.findForUpdate(pollId).orElse(null);
        if (poll == null) {
            throw new ResourceNotFoundException("Anket", pollId);
        }
        return poll;
    }

    private Poll findPoll(Long pollId) {
        Poll poll = pollRepository.findById(pollId).orElse(null);
        if (poll == null) {
            throw new ResourceNotFoundException("Anket", pollId);
        }
        return poll;
    }

    private Poll findPollWithOptions(Long pollId) {
        Poll poll = pollRepository.findWithOptionsById(pollId).orElse(null);
        if (poll == null) {
            throw new ResourceNotFoundException("Anket", pollId);
        }
        return poll;
    }
}
