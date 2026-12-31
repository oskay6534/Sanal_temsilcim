package com.sanaltemsilcim.gorev3_interaction.poll.controller;

import com.sanaltemsilcim.common.ApiProblem;
import com.sanaltemsilcim.gorev3_interaction.common.ApiResponse;
import com.sanaltemsilcim.gorev3_interaction.poll.dto.CreatePollRequest;
import com.sanaltemsilcim.gorev3_interaction.poll.dto.EligibilityResponse;
import com.sanaltemsilcim.gorev3_interaction.poll.dto.PollResponse;
import com.sanaltemsilcim.gorev3_interaction.poll.dto.PollResultResponse;
import com.sanaltemsilcim.gorev3_interaction.poll.dto.VoteRequest;
import com.sanaltemsilcim.gorev3_interaction.poll.service.PollService;
import com.sanaltemsilcim.gorev4_academic.security.AcademicAccess;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/polls")
@RequiredArgsConstructor
public class PollController {

    private final PollService pollService;
    private final AcademicAccess access;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PollResponse> create(@Valid @RequestBody CreatePollRequest request) {
        return ApiResponse.success(
                "Anket oluşturuldu",
                pollService.createPoll(
                        new CreatePollRequest(
                                request.getAcilanDersId(),
                                request.getQuestion(),
                                request.getDescription(),
                                access.userId(),
                                request.getExpiresAt(),
                                request.getOptions())));
    }

    @GetMapping
    public ApiResponse<List<PollResponse>> list(
            @RequestParam(required = false) Long acilanDersId,
            @RequestParam(defaultValue = "true") boolean activeOnly) {
        if (acilanDersId != null) access.requireRead(acilanDersId);
        if (acilanDersId != null || access.role("ADMIN")) {
            return ApiResponse.success(pollService.listPolls(acilanDersId, activeOnly, null, null));
        }
        Long instructor = access.role("AKADEMISYEN") ? access.userId() : null;
        Long student = access.role("OGRENCI") ? access.userId() : null;
        if (instructor == null && student == null) return ApiResponse.success(List.of());
        return ApiResponse.success(pollService.listPolls(null, activeOnly, instructor, student));
    }

    @GetMapping("/{id}")
    public ApiResponse<PollResponse> get(@PathVariable Long id) {
        PollResponse poll = pollService.getPoll(id);
        access.requireRead(poll.getAcilanDersId());
        return ApiResponse.success(poll);
    }

    @PostMapping("/{id}/votes")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Void> vote(@PathVariable Long id, @Valid @RequestBody VoteRequest request) {
        access.requireStudent(pollService.getPoll(id).getAcilanDersId());
        pollService.vote(id, new VoteRequest(request.getOptionId(), access.userId()));
        return ApiResponse.success("Oyunuz kaydedildi", null);
    }

    @GetMapping("/{id}/eligibility")
    public ApiResponse<EligibilityResponse> eligibility(
            @PathVariable Long id, @RequestParam(required = false) Long optionId) {
        access.requireRead(pollService.getPoll(id).getAcilanDersId());
        return ApiResponse.success(pollService.checkEligibility(id, access.userId(), optionId));
    }

    @GetMapping("/{id}/results")
    public ApiResponse<PollResultResponse> results(@PathVariable Long id) {
        access.requireRead(pollService.getPoll(id).getAcilanDersId());
        return ApiResponse.success(pollService.getResults(id));
    }

    @PatchMapping("/{id}/close")
    public ApiResponse<PollResponse> close(@PathVariable Long id) {
        PollResponse poll = pollService.getPoll(id);
        if (!access.manages(poll.getAcilanDersId())
                && !(poll.getCreatedBy() == access.userId()
                        && access.manages(poll.getAcilanDersId()))) throw ApiProblem.forbidden();
        return ApiResponse.success("Anket kapatıldı", pollService.closePoll(id));
    }
}
