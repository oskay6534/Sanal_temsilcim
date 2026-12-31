package com.sanaltemsilcim.gorev3_interaction.request.controller;

import com.sanaltemsilcim.common.ApiProblem;
import com.sanaltemsilcim.gorev3_interaction.common.ApiResponse;
import com.sanaltemsilcim.gorev3_interaction.request.dto.AllowedTransitionsResponse;
import com.sanaltemsilcim.gorev3_interaction.request.dto.CreateStudentRequest;
import com.sanaltemsilcim.gorev3_interaction.request.dto.RequestStatusHistoryResponse;
import com.sanaltemsilcim.gorev3_interaction.request.dto.RequestSummaryResponse;
import com.sanaltemsilcim.gorev3_interaction.request.dto.StudentRequestResponse;
import com.sanaltemsilcim.gorev3_interaction.request.dto.UpdateRequestStatus;
import com.sanaltemsilcim.gorev3_interaction.request.entity.RequestStatus;
import com.sanaltemsilcim.gorev3_interaction.request.service.StudentRequestService;
import com.sanaltemsilcim.gorev4_academic.security.AcademicAccess;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class StudentRequestController {

    private final StudentRequestService service;
    private final AcademicAccess access;

    @PostMapping("/requests")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<StudentRequestResponse> create(
            @Valid @RequestBody CreateStudentRequest request) {
        return ApiResponse.success(
                "Talebiniz alındı",
                service.create(
                        new CreateStudentRequest(
                                request.getAcilanDersId(),
                                access.userId(),
                                request.getType(),
                                request.getSubject(),
                                request.getDescription())));
    }

    @GetMapping("/requests")
    public ApiResponse<List<StudentRequestResponse>> list(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long acilanDersId,
            @RequestParam(required = false) RequestStatus status) {
        if (studentId != null
                && studentId != access.userId()
                && !access.role("ADMIN")
                && (acilanDersId == null || !access.manages(acilanDersId)))
            throw ApiProblem.forbidden();
        if (studentId == null
                && !access.role("ADMIN")
                && (acilanDersId == null || !access.manages(acilanDersId)))
            studentId = access.userId();
        return ApiResponse.success(service.list(studentId, acilanDersId, status));
    }

    @GetMapping("/requests/me")
    public ApiResponse<List<StudentRequestResponse>> mine() {
        return ApiResponse.success(service.getMyRequests(access.userId()));
    }

    @GetMapping("/requests/summary")
    public ApiResponse<RequestSummaryResponse> summary(@RequestParam Long acilanDersId) {
        requireReviewer(acilanDersId);
        return ApiResponse.success(service.summarize(acilanDersId));
    }

    @GetMapping("/requests/{id}")
    public ApiResponse<StudentRequestResponse> get(@PathVariable Long id) {
        return ApiResponse.success(visible(id));
    }

    @GetMapping("/requests/{id}/history")
    public ApiResponse<List<RequestStatusHistoryResponse>> history(@PathVariable Long id) {
        visible(id);
        return ApiResponse.success(service.getHistory(id));
    }

    @GetMapping("/requests/{id}/allowed-transitions")
    public ApiResponse<AllowedTransitionsResponse> allowedTransitions(@PathVariable Long id) {
        visible(id);
        return ApiResponse.success(service.getAllowedTransitions(id));
    }

    @PatchMapping("/requests/{id}/status")
    public ApiResponse<StudentRequestResponse> updateStatus(
            @PathVariable Long id, @Valid @RequestBody UpdateRequestStatus request) {
        requireReviewer(service.getById(id).getAcilanDersId());
        return ApiResponse.success(
                "Talep durumu güncellendi",
                service.updateStatus(
                        id, new UpdateRequestStatus(request.getStatus(), access.userId())));
    }

    /** Bir dersin talepleri: yalnızca dersin akademisyeni veya yönetici (reviewerId) görebilir. */
    @GetMapping("/courses/{acilanDersId}/requests")
    public ApiResponse<List<StudentRequestResponse>> byCourse(
            @PathVariable Long acilanDersId, @RequestParam(required = false) RequestStatus status) {
        requireReviewer(acilanDersId);
        return ApiResponse.success(
                service.getRequestsByCourse(acilanDersId, access.userId(), status));
    }

    private StudentRequestResponse visible(long id) {
        var talep = service.getById(id);
        if (talep.getStudentId() != access.userId() && !access.manages(talep.getAcilanDersId()))
            throw ApiProblem.forbidden();
        return talep;
    }

    private void requireReviewer(long ders) {
        if (!access.manages(ders)) throw ApiProblem.forbidden();
    }
}
