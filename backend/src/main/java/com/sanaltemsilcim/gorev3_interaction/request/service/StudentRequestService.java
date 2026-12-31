package com.sanaltemsilcim.gorev3_interaction.request.service;

import com.sanaltemsilcim.gorev3_interaction.common.BusinessRuleException;
import com.sanaltemsilcim.gorev3_interaction.common.ResourceNotFoundException;
import com.sanaltemsilcim.gorev3_interaction.common.academic.AcademicLookup;
import com.sanaltemsilcim.gorev3_interaction.request.dto.AllowedTransitionsResponse;
import com.sanaltemsilcim.gorev3_interaction.request.dto.CreateStudentRequest;
import com.sanaltemsilcim.gorev3_interaction.request.dto.RequestStatusHistoryResponse;
import com.sanaltemsilcim.gorev3_interaction.request.dto.RequestSummaryResponse;
import com.sanaltemsilcim.gorev3_interaction.request.dto.StudentRequestResponse;
import com.sanaltemsilcim.gorev3_interaction.request.dto.UpdateRequestStatus;
import com.sanaltemsilcim.gorev3_interaction.request.entity.RequestStatus;
import com.sanaltemsilcim.gorev3_interaction.request.entity.RequestStatusHistory;
import com.sanaltemsilcim.gorev3_interaction.request.entity.StudentRequest;
import com.sanaltemsilcim.gorev3_interaction.request.repository.RequestStatusHistoryRepository;
import com.sanaltemsilcim.gorev3_interaction.request.repository.StudentRequestRepository;
import com.sanaltemsilcim.gorev3_interaction.request.state.RequestState;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentRequestService {

    private final StudentRequestRepository repository;
    private final RequestStatusHistoryRepository historyRepository;
    private final AcademicLookup academicLookup;

    /** Yeni istek/şikâyet oluşturur. Başlangıç durumu her zaman SUBMITTED'dır. */
    @Transactional
    public StudentRequestResponse create(CreateStudentRequest request) {
        if (!academicLookup.courseExists(request.getAcilanDersId())) {
            throw new ResourceNotFoundException("Açılan ders", request.getAcilanDersId());
        }
        if (!academicLookup.isActiveStudentOfCourse(
                request.getStudentId(), request.getAcilanDersId())) {
            throw new BusinessRuleException(
                    "NOT_ACTIVE_STUDENT",
                    "Talep oluşturmak için bu derse aktif kayıtlı bir öğrenci olmalısınız.");
        }

        StudentRequest entity =
                new StudentRequest(
                        request.getAcilanDersId(),
                        request.getStudentId(),
                        request.getType(),
                        request.getSubject().trim(),
                        request.getDescription().trim());
        StudentRequest saved = repository.save(entity);

        // İlk geçmiş kaydı: durum yok -> SUBMITTED, işlemi talebi açan öğrenci yapmıştır.
        historyRepository.save(
                new RequestStatusHistory(saved, null, saved.getStatus(), saved.getStudentId()));

        log.info(
                "Öğrenci talebi oluşturuldu: id={}, studentId={}",
                saved.getId(),
                saved.getStudentId());
        return StudentRequestResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public StudentRequestResponse getById(Long id) {
        return StudentRequestResponse.from(find(id));
    }

    /** Üç filtre de isteğe bağlıdır ve birleşebilir; en yeni talep en üstte gelir. */
    @Transactional(readOnly = true)
    public List<StudentRequestResponse> list(
            Long studentId, Long acilanDersId, RequestStatus status) {
        List<StudentRequest> records = repository.findRequests(studentId, acilanDersId, status);
        List<StudentRequestResponse> responses = new ArrayList<>();
        for (StudentRequest studentRequest : records) {
            responses.add(StudentRequestResponse.from(studentRequest));
        }
        return responses;
    }

    /** Öğrencinin kendi talepleri (kimlik doğrulama entegre olunca studentId JWT'den alınacak). */
    @Transactional(readOnly = true)
    public List<StudentRequestResponse> getMyRequests(Long studentId) {
        return list(studentId, null, null);
    }

    /** Bir dersin tüm talepleri; yalnızca dersin akademisyeni veya yönetici görebilir. */
    @Transactional(readOnly = true)
    public List<StudentRequestResponse> getRequestsByCourse(
            Long acilanDersId, Long reviewerId, RequestStatus status) {
        requireCourse(acilanDersId);
        requireReviewer(reviewerId, acilanDersId);
        return list(null, acilanDersId, status);
    }

    /** Durumu State Pattern kurallarına göre değiştirir ve geçmiş kaydı düşer. */
    @Transactional
    public StudentRequestResponse updateStatus(Long id, UpdateRequestStatus update) {
        StudentRequest request = repository.findForUpdate(id).orElse(null);
        if (request == null) {
            throw new ResourceNotFoundException("Talep", id);
        }
        requireReviewer(update.getReviewerId(), request.getAcilanDersId());

        RequestStatus previous = request.changeStatus(update.getStatus());
        historyRepository.save(
                new RequestStatusHistory(
                        request, previous, request.getStatus(), update.getReviewerId()));

        log.info("Talep durumu güncellendi: id={}, {} -> {}", id, previous, request.getStatus());
        return StudentRequestResponse.from(request);
    }

    /** Talebin bulunduğu State nesnesine "nereye geçebilirsin?" diye sorar. */
    @Transactional(readOnly = true)
    public AllowedTransitionsResponse getAllowedTransitions(Long id) {
        StudentRequest request = find(id);
        return AllowedTransitionsResponse.of(id, RequestState.of(request.getStatus()));
    }

    @Transactional(readOnly = true)
    public List<RequestStatusHistoryResponse> getHistory(Long id) {
        find(id); // yoksa 404
        List<RequestStatusHistoryResponse> responses = new ArrayList<>();
        for (RequestStatusHistory change :
                historyRepository.findByRequestIdOrderByChangedAtAscIdAsc(id)) {
            responses.add(RequestStatusHistoryResponse.from(change));
        }
        return responses;
    }

    /** Dersteki taleplerin duruma göre dağılımı (değeri 0 olan durumlar da görünür). */
    @Transactional(readOnly = true)
    public RequestSummaryResponse summarize(Long acilanDersId) {
        requireCourse(acilanDersId);
        Map<RequestStatus, Long> byStatus = new EnumMap<>(RequestStatus.class);
        for (RequestStatus s : RequestStatus.values()) {
            byStatus.put(s, repository.countByAcilanDersIdAndStatus(acilanDersId, s));
        }
        long total = repository.countByAcilanDersId(acilanDersId);
        return new RequestSummaryResponse(acilanDersId, total, byStatus);
    }

    private void requireCourse(Long acilanDersId) {
        if (!academicLookup.courseExists(acilanDersId)) {
            throw new ResourceNotFoundException("Açılan ders", acilanDersId);
        }
    }

    private void requireReviewer(Long reviewerId, Long acilanDersId) {
        if (!academicLookup.isInstructorOrAdmin(reviewerId, acilanDersId)) {
            throw new BusinessRuleException(
                    "NOT_AUTHORIZED",
                    "Bu işlem için dersin akademisyeni veya yönetici olmalısınız.");
        }
    }

    private StudentRequest find(Long id) {
        StudentRequest studentRequest = repository.findById(id).orElse(null);
        if (studentRequest == null) {
            throw new ResourceNotFoundException("Öğrenci talebi", id);
        }
        return studentRequest;
    }
}
