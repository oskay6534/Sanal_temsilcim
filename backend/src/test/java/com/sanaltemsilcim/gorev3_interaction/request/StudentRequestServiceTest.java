package com.sanaltemsilcim.gorev3_interaction.request;

import com.sanaltemsilcim.gorev3_interaction.common.BusinessRuleException;
import com.sanaltemsilcim.gorev3_interaction.common.ResourceNotFoundException;
import com.sanaltemsilcim.gorev3_interaction.common.academic.AcademicLookup;
import com.sanaltemsilcim.gorev3_interaction.request.dto.CreateStudentRequest;
import com.sanaltemsilcim.gorev3_interaction.request.dto.StudentRequestResponse;
import com.sanaltemsilcim.gorev3_interaction.request.dto.UpdateRequestStatus;
import com.sanaltemsilcim.gorev3_interaction.request.entity.RequestStatus;
import com.sanaltemsilcim.gorev3_interaction.request.entity.RequestStatusHistory;
import com.sanaltemsilcim.gorev3_interaction.request.entity.RequestType;
import com.sanaltemsilcim.gorev3_interaction.request.entity.StudentRequest;
import com.sanaltemsilcim.gorev3_interaction.request.repository.RequestStatusHistoryRepository;
import com.sanaltemsilcim.gorev3_interaction.request.repository.StudentRequestRepository;
import com.sanaltemsilcim.gorev3_interaction.request.service.StudentRequestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentRequestServiceTest {

    @Mock StudentRequestRepository repository;
    @Mock RequestStatusHistoryRepository historyRepository;
    @Mock AcademicLookup academicLookup;
    @InjectMocks StudentRequestService service;

    private StudentRequest stored;

    @BeforeEach
    void setUp() {
        stored = new StudentRequest(10L, 2L, RequestType.COMPLAINT, "Konu", "Açıklama");
    }

    private CreateStudentRequest createRequest() {
        return new CreateStudentRequest(10L, 2L, RequestType.REQUEST, " Konu ", " Açıklama ");
    }

    @Test
    void create_savesRequestAsSubmitted_andWritesFirstHistoryRow() {
        when(academicLookup.courseExists(10L)).thenReturn(true);
        when(academicLookup.isActiveStudentOfCourse(2L, 10L)).thenReturn(true);
        when(repository.save(any(StudentRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        StudentRequestResponse response = service.create(createRequest());

        assertEquals(RequestStatus.SUBMITTED, response.getStatus());
        assertEquals("Konu", response.getSubject());
        ArgumentCaptor<RequestStatusHistory> captor = ArgumentCaptor.forClass(RequestStatusHistory.class);
        verify(historyRepository).save(captor.capture());
        assertNull(captor.getValue().getOldStatus());
        assertEquals(RequestStatus.SUBMITTED, captor.getValue().getNewStatus());
    }

    @Test
    void create_rejectsStudentNotEnrolledInCourse() {
        when(academicLookup.courseExists(10L)).thenReturn(true);
        when(academicLookup.isActiveStudentOfCourse(2L, 10L)).thenReturn(false);
        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> service.create(createRequest()));
        assertEquals("NOT_ACTIVE_STUDENT", ex.getCode());
        verifyNoInteractions(repository, historyRepository);
    }

    @Test
    void create_rejectsUnknownCourse() {
        when(academicLookup.courseExists(10L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> service.create(createRequest()));
    }

    @Test
    void updateStatus_movesToInReview_andWritesHistory() {
        when(repository.findForUpdate(1L)).thenReturn(Optional.of(stored));
        when(academicLookup.isInstructorOrAdmin(1L, 10L)).thenReturn(true);

        StudentRequestResponse response = service.updateStatus(1L, new UpdateRequestStatus(RequestStatus.IN_REVIEW, 1L));

        assertEquals(RequestStatus.IN_REVIEW, response.getStatus());
        ArgumentCaptor<RequestStatusHistory> captor = ArgumentCaptor.forClass(RequestStatusHistory.class);
        verify(historyRepository).save(captor.capture());
        assertEquals(RequestStatus.SUBMITTED, captor.getValue().getOldStatus());
        assertEquals(RequestStatus.IN_REVIEW, captor.getValue().getNewStatus());
        assertEquals(1L, captor.getValue().getChangedBy());
    }

    @Test
    void updateStatus_rejectsInvalidTransition_andWritesNoHistory() {
        when(repository.findForUpdate(1L)).thenReturn(Optional.of(stored));
        when(academicLookup.isInstructorOrAdmin(1L, 10L)).thenReturn(true);

        assertThrows(BusinessRuleException.class,
                () -> service.updateStatus(1L, new UpdateRequestStatus(RequestStatus.RESOLVED, 1L)));
        verifyNoInteractions(historyRepository);
        assertEquals(RequestStatus.SUBMITTED, stored.getStatus());
    }

    @Test
    void updateStatus_rejectsReviewerWhoIsNotInstructorOrAdmin() {
        when(repository.findForUpdate(1L)).thenReturn(Optional.of(stored));
        when(academicLookup.isInstructorOrAdmin(99L, 10L)).thenReturn(false);

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.updateStatus(1L, new UpdateRequestStatus(RequestStatus.IN_REVIEW, 99L)));
        assertEquals("NOT_AUTHORIZED", ex.getCode());
        assertEquals(RequestStatus.SUBMITTED, stored.getStatus());
    }

    @Test
    void getAllowedTransitions_forSubmitted_isInReviewOnly() {
        when(repository.findById(1L)).thenReturn(Optional.of(stored));
        var response = service.getAllowedTransitions(1L);
        assertEquals(RequestStatus.SUBMITTED, response.getCurrent());
        assertEquals(java.util.List.of(RequestStatus.IN_REVIEW), response.getAllowed());
        assertFalse(response.isFinalState());
    }

    @Test
    void getRequestsByCourse_rejectsNonReviewer() {
        when(academicLookup.courseExists(10L)).thenReturn(true);
        when(academicLookup.isInstructorOrAdmin(2L, 10L)).thenReturn(false);
        assertThrows(BusinessRuleException.class, () -> service.getRequestsByCourse(10L, 2L, null));
    }

    @Test
    void getById_throwsNotFound_whenMissing() {
        when(repository.findById(5L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getById(5L));
    }

    @Test
    void getHistory_throwsNotFound_whenRequestMissing() {
        when(repository.findById(5L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getHistory(5L));
    }
}
