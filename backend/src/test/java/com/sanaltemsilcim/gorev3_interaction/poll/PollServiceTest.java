package com.sanaltemsilcim.gorev3_interaction.poll;

import com.sanaltemsilcim.gorev3_interaction.common.BadRequestException;
import com.sanaltemsilcim.gorev3_interaction.common.BusinessRuleException;
import com.sanaltemsilcim.gorev3_interaction.common.ResourceNotFoundException;
import com.sanaltemsilcim.gorev3_interaction.common.academic.AcademicLookup;
import com.sanaltemsilcim.gorev3_interaction.poll.dto.CreatePollRequest;
import com.sanaltemsilcim.gorev3_interaction.poll.dto.PollResponse;
import com.sanaltemsilcim.gorev3_interaction.poll.dto.PollResultResponse;
import com.sanaltemsilcim.gorev3_interaction.poll.dto.VoteRequest;
import com.sanaltemsilcim.gorev3_interaction.poll.eligibility.EligibilityFailure;
import com.sanaltemsilcim.gorev3_interaction.poll.eligibility.PollEligibilityChain;
import com.sanaltemsilcim.gorev3_interaction.poll.eligibility.PollEligibilityException;
import com.sanaltemsilcim.gorev3_interaction.poll.entity.Poll;
import com.sanaltemsilcim.gorev3_interaction.poll.repository.PollOptionRepository;
import com.sanaltemsilcim.gorev3_interaction.poll.repository.PollRepository;
import com.sanaltemsilcim.gorev3_interaction.poll.repository.PollVoteRepository;
import com.sanaltemsilcim.gorev3_interaction.poll.service.PollService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PollServiceTest {

    @Mock PollRepository pollRepository;
    @Mock PollOptionRepository pollOptionRepository;
    @Mock PollVoteRepository pollVoteRepository;
    @Mock PollEligibilityChain eligibilityChain;
    @Mock AcademicLookup academicLookup;
    @InjectMocks PollService pollService;

    private Poll poll;

    @BeforeEach
    void setUp() {
        poll = new Poll(10L, "Soru?", null, 1L, Instant.now().plus(1, ChronoUnit.DAYS));
        poll.addOption("A");
        poll.addOption("B");
        ReflectionTestUtils.setField(poll, "id", 1L);
        ReflectionTestUtils.setField(poll.getOptions().get(0), "id", 5L);
        ReflectionTestUtils.setField(poll.getOptions().get(1), "id", 6L);
    }

    private CreatePollRequest createRequest(List<String> options) {
        return new CreatePollRequest(10L, "Hangi gün?", null, 1L,
                Instant.now().plus(2, ChronoUnit.DAYS), options);
    }

    // ---------- createPoll ----------
    @Test
    void createPoll_savesPoll_whenCreatorIsAuthorized() {
        when(academicLookup.courseExists(10L)).thenReturn(true);
        when(academicLookup.isInstructorOrAdmin(1L, 10L)).thenReturn(true);
        when(pollRepository.save(any(Poll.class))).thenAnswer(inv -> inv.getArgument(0));

        PollResponse response = pollService.createPoll(createRequest(List.of("Pazartesi", "Cuma")));

        assertEquals(2, response.getOptions().size());
        verify(pollRepository).save(any(Poll.class));
    }

    @Test
    void createPoll_rejectsDuplicateOptions_ignoringCaseAndSpaces() {
        assertThrows(BadRequestException.class,
                () -> pollService.createPoll(createRequest(List.of("Evet", " evet "))));
        verifyNoInteractions(pollRepository);
    }

    @Test
    void createPoll_rejectsUnknownCourse() {
        when(academicLookup.courseExists(10L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class,
                () -> pollService.createPoll(createRequest(List.of("A", "B"))));
    }

    @Test
    void createPoll_rejectsUnauthorizedCreator() {
        when(academicLookup.courseExists(10L)).thenReturn(true);
        when(academicLookup.isInstructorOrAdmin(1L, 10L)).thenReturn(false);
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> pollService.createPoll(createRequest(List.of("A", "B"))));
        assertEquals("NOT_AUTHORIZED", ex.getCode());
        verify(pollRepository, never()).save(any());
    }

    // ---------- vote ----------
    @Test
    void vote_savesVote_whenChainPasses() {
        when(pollRepository.findForUpdate(1L)).thenReturn(Optional.of(poll));
        when(pollOptionRepository.getReferenceById(5L)).thenReturn(poll.getOptions().get(0));

        pollService.vote(1L, new VoteRequest(5L, 42L));

        verify(eligibilityChain).verify(any());
        verify(pollVoteRepository).saveAndFlush(any());
    }

    @Test
    void vote_doesNotSave_whenChainRejects() {
        when(pollRepository.findForUpdate(1L)).thenReturn(Optional.of(poll));
        doThrow(new PollEligibilityException(EligibilityFailure.ALREADY_VOTED, "Zaten oy kullandınız"))
                .when(eligibilityChain).verify(any());

        assertThrows(PollEligibilityException.class, () -> pollService.vote(1L, new VoteRequest(5L, 42L)));
        verify(pollVoteRepository, never()).saveAndFlush(any());
    }

    @Test
    void vote_throwsNotFound_whenPollMissing() {
        when(pollRepository.findForUpdate(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> pollService.vote(99L, new VoteRequest(5L, 42L)));
        verifyNoInteractions(eligibilityChain);
    }

    // ---------- results ----------
    @Test
    void getResults_calculatesCountsAndPercentages() {
        when(pollRepository.findWithOptionsById(1L)).thenReturn(Optional.of(poll));
        PollVoteRepository.OptionVoteCount a = countOf(5L, 3);
        PollVoteRepository.OptionVoteCount b = countOf(6L, 1);
        when(pollVoteRepository.countVotesByOption(1L)).thenReturn(List.of(a, b));

        PollResultResponse result = pollService.getResults(1L);

        assertEquals(4, result.getTotalVotes());
        assertEquals(75.0, result.getResults().get(0).getPercentage());
        assertEquals(25.0, result.getResults().get(1).getPercentage());
    }

    @Test
    void getResults_returnsZeroPercent_whenNoVotes() {
        when(pollRepository.findWithOptionsById(1L)).thenReturn(Optional.of(poll));
        when(pollVoteRepository.countVotesByOption(1L)).thenReturn(List.of());

        PollResultResponse result = pollService.getResults(1L);

        assertEquals(0, result.getTotalVotes());
        assertTrue(result.getResults().stream().allMatch(r -> r.getPercentage() == 0.0));
    }

    // ---------- close ----------
    @Test
    void closePoll_makesPollInactive() {
        when(pollRepository.findForUpdate(1L)).thenReturn(Optional.of(poll));
        PollResponse response = pollService.closePoll(1L);
        assertFalse(response.isActive());
    }

    private PollVoteRepository.OptionVoteCount countOf(Long optionId, long count) {
        return new PollVoteRepository.OptionVoteCount() {
            public Long getOptionId() { return optionId; }
            public long getVoteCount() { return count; }
        };
    }
}
