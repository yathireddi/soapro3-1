package com.soapro.enrollment.service;

import com.soapro.enrollment.client.CourseClient;
import com.soapro.enrollment.dto.CourseDto;
import com.soapro.enrollment.dto.EnrollmentResponse;
import com.soapro.enrollment.entity.Enrollment;
import com.soapro.enrollment.exception.DuplicateEnrollmentException;
import com.soapro.enrollment.exception.UnauthorizedAccessException;
import com.soapro.enrollment.repository.EnrollmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private CourseClient courseClient;

    @InjectMocks
    private EnrollmentService enrollmentService;

    private CourseDto sampleCourse;
    private Enrollment sampleEnrollment;

    @BeforeEach
    void setUp() {
        sampleCourse = new CourseDto(1L, "CS101", "Distributed Systems", "Dr. Alan Turing", 30, 0, 30, new BigDecimal("299.99"));
        sampleEnrollment = Enrollment.builder()
                .id(10L)
                .studentId(5L)
                .courseId(1L)
                .status("PENDING_PAYMENT")
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Create Enrollment - Success Scenario with Feign Decrement")
    void createEnrollment_Success() {
        when(enrollmentRepository.existsByStudentIdAndCourseId(5L, 1L)).thenReturn(false);
        when(courseClient.deductSeat(1L)).thenReturn(sampleCourse);
        when(enrollmentRepository.save(any(Enrollment.class))).thenReturn(sampleEnrollment);

        EnrollmentResponse response = enrollmentService.createEnrollment(5L, 1L);

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals(5L, response.getStudentId());
        assertEquals("PENDING_PAYMENT", response.getStatus());
        assertEquals(new BigDecimal("299.99"), response.getCoursePrice());
        verify(courseClient, times(1)).deductSeat(1L);
        verify(enrollmentRepository, times(1)).save(any(Enrollment.class));
    }

    @Test
    @DisplayName("Create Enrollment - Duplicate Rejection Scenario")
    void createEnrollment_Duplicate_ThrowsException() {
        when(enrollmentRepository.existsByStudentIdAndCourseId(5L, 1L)).thenReturn(true);

        assertThrows(DuplicateEnrollmentException.class, () -> enrollmentService.createEnrollment(5L, 1L));
        verify(courseClient, never()).deductSeat(anyLong());
        verify(enrollmentRepository, never()).save(any(Enrollment.class));
    }

    @Test
    @DisplayName("Create Enrollment - Null Identity Rejection")
    void createEnrollment_NullStudentId_ThrowsUnauthorized() {
        assertThrows(UnauthorizedAccessException.class, () -> enrollmentService.createEnrollment(null, 1L));
        verify(courseClient, never()).deductSeat(anyLong());
    }

    @Test
    @DisplayName("Create Enrollment - Seat Compensation on Persistence Failure")
    void createEnrollment_CompensatesSeatOnSaveFailure() {
        when(enrollmentRepository.existsByStudentIdAndCourseId(5L, 1L)).thenReturn(false);
        when(courseClient.deductSeat(1L)).thenReturn(sampleCourse);
        when(enrollmentRepository.save(any(Enrollment.class))).thenThrow(new RuntimeException("Database error"));

        assertThrows(RuntimeException.class, () -> enrollmentService.createEnrollment(5L, 1L));
        verify(courseClient, times(1)).deductSeat(1L);
        // Verify compensation action was triggered
        verify(courseClient, times(1)).releaseSeat(1L);
    }

    @Test
    @DisplayName("Get Enrollment - Ownership Verified Success")
    void getEnrollmentById_OwnershipSuccess() {
        when(enrollmentRepository.findById(10L)).thenReturn(Optional.of(sampleEnrollment));
        when(courseClient.getCourseById(1L)).thenReturn(sampleCourse);

        EnrollmentResponse response = enrollmentService.getEnrollmentById(10L, 5L, "ROLE_STUDENT");

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals(5L, response.getStudentId());
    }

    @Test
    @DisplayName("Get Enrollment - Missing Authenticated Identity Rejection")
    void getEnrollmentById_MissingUserId_ThrowsUnauthorized() {
        assertThrows(UnauthorizedAccessException.class, () -> enrollmentService.getEnrollmentById(10L, null, "ROLE_STUDENT"));
    }

    @Test
    @DisplayName("Get Enrollment - Ownership Denied Scenario")
    void getEnrollmentById_OwnershipDenied_ThrowsException() {
        when(enrollmentRepository.findById(10L)).thenReturn(Optional.of(sampleEnrollment));

        // Different user ID requesting enrollment
        assertThrows(UnauthorizedAccessException.class, () -> enrollmentService.getEnrollmentById(10L, 999L, "ROLE_STUDENT"));
    }

    @Test
    @DisplayName("Get Enrollment - Admin Override Allowed")
    void getEnrollmentById_AdminAllowed() {
        when(enrollmentRepository.findById(10L)).thenReturn(Optional.of(sampleEnrollment));
        when(courseClient.getCourseById(1L)).thenReturn(sampleCourse);

        // Different user ID but has ROLE_ADMIN
        EnrollmentResponse response = enrollmentService.getEnrollmentById(10L, 999L, "ROLE_ADMIN");

        assertNotNull(response);
        assertEquals(10L, response.getId());
    }

    @Test
    @DisplayName("Update Status - Disallow Regressing COMPLETED Enrollment")
    void updateStatus_CompletedEnrollment_ThrowsException() {
        sampleEnrollment.setStatus("COMPLETED");
        when(enrollmentRepository.findById(10L)).thenReturn(Optional.of(sampleEnrollment));

        assertThrows(IllegalStateException.class, () -> enrollmentService.updateStatus(10L, "PENDING_PAYMENT"));
    }

    @Test
    @DisplayName("Update Status - Valid Transition to COMPLETED")
    void updateStatus_Success() {
        when(enrollmentRepository.findById(10L)).thenReturn(Optional.of(sampleEnrollment));
        when(enrollmentRepository.save(any(Enrollment.class))).thenReturn(sampleEnrollment);

        EnrollmentResponse response = enrollmentService.updateStatus(10L, "COMPLETED");

        assertNotNull(response);
        verify(enrollmentRepository, times(1)).save(any(Enrollment.class));
    }
}
