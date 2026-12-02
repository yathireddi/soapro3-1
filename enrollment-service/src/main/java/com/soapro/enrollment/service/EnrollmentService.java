package com.soapro.enrollment.service;

import com.soapro.enrollment.client.CourseClient;
import com.soapro.enrollment.dto.CourseDto;
import com.soapro.enrollment.dto.EnrollmentResponse;
import com.soapro.enrollment.entity.Enrollment;
import com.soapro.enrollment.exception.DuplicateEnrollmentException;
import com.soapro.enrollment.exception.EnrollmentNotFoundException;
import com.soapro.enrollment.exception.UnauthorizedAccessException;
import com.soapro.enrollment.repository.EnrollmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseClient courseClient;

    @Autowired
    public EnrollmentService(EnrollmentRepository enrollmentRepository, CourseClient courseClient) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseClient = courseClient;
    }

    @Transactional
    public EnrollmentResponse createEnrollment(Long studentId, Long courseId) {
        if (studentId == null) {
            throw new UnauthorizedAccessException("Authentication required. Missing authenticated user identity.");
        }
        if (courseId == null) {
            throw new IllegalArgumentException("Course ID cannot be null");
        }

        if (enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new DuplicateEnrollmentException("Student " + studentId + " is already enrolled in Course " + courseId);
        }

        // Inter-service call to Course Service to verify and deduct seat atomically
        CourseDto course;
        try {
            course = courseClient.deductSeat(courseId);
        } catch (feign.FeignException ex) {
            // Only the existing structured Course Full error triggers recommendations.
            if (ex.status() != 400 || !isCourseFull(ex)) {
                throw ex;
            }
            List<CourseDto> alternatives;
            boolean recommendationsAvailable = true;
            try {
                alternatives = courseClient.getRecommendations(courseId);
            } catch (feign.FeignException recommendationFailure) {
                alternatives = java.util.Collections.emptyList();
                recommendationsAvailable = false;
            }
            throw new com.soapro.enrollment.exception.CourseFullException(courseId, alternatives, recommendationsAvailable);
        }

        Enrollment enrollment = Enrollment.builder()
                .studentId(studentId)
                .courseId(courseId)
                .status("PENDING_PAYMENT")
                .build();

        Enrollment saved;
        try {
            saved = enrollmentRepository.save(enrollment);
        } catch (Exception e) {
            // Compensating action: roll back the seat deduction in Course Service
            try {
                courseClient.releaseSeat(courseId);
            } catch (Exception compEx) {
                // Log compensation error
            }
            throw e;
        }

        return EnrollmentResponse.builder()
                .id(saved.getId())
                .studentId(saved.getStudentId())
                .courseId(saved.getCourseId())
                .courseCode(course.getCourseCode())
                .courseTitle(course.getTitle())
                .coursePrice(course.getPrice())
                .status(saved.getStatus())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    private boolean isCourseFull(feign.FeignException ex) {
        try {
            return "Course Full".equals(new com.fasterxml.jackson.databind.ObjectMapper()
                    .readTree(ex.contentUTF8()).path("error").asText());
        } catch (com.fasterxml.jackson.core.JsonProcessingException invalidBody) {
            return false;
        }
    }

    public EnrollmentResponse getEnrollmentById(Long id, Long authenticatedUserId, String userRole) {
        if (authenticatedUserId == null) {
            throw new UnauthorizedAccessException("Authentication required. Missing authenticated user identity.");
        }

        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new EnrollmentNotFoundException("Enrollment with ID " + id + " not found"));

        // Enforce ownership: only the enrolled student or an ADMIN can view the enrollment
        if (!authenticatedUserId.equals(enrollment.getStudentId())
                && (userRole == null || !userRole.contains("ADMIN"))) {
            throw new UnauthorizedAccessException("Access denied. You can only view your own enrollments.");
        }

        CourseDto course = null;
        try {
            course = courseClient.getCourseById(enrollment.getCourseId());
        } catch (Exception e) {
            // Keep fallback metadata if external call fails
        }

        return EnrollmentResponse.builder()
                .id(enrollment.getId())
                .studentId(enrollment.getStudentId())
                .courseId(enrollment.getCourseId())
                .courseCode(course != null ? course.getCourseCode() : "CS" + enrollment.getCourseId())
                .courseTitle(course != null ? course.getTitle() : "Course Details")
                .coursePrice(course != null ? course.getPrice() : BigDecimal.ZERO)
                .status(enrollment.getStatus())
                .createdAt(enrollment.getCreatedAt())
                .build();
    }

    public List<EnrollmentResponse> getEnrollmentsByStudent(Long studentId) {
        if (studentId == null) {
            throw new UnauthorizedAccessException("Authentication required. Missing authenticated user identity.");
        }
        return enrollmentRepository.findByStudentId(studentId).stream()
                .map(e -> getEnrollmentById(e.getId(), studentId, "ROLE_STUDENT"))
                .collect(Collectors.toList());
    }

    @Transactional
    public EnrollmentResponse updateStatus(Long id, String status) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new EnrollmentNotFoundException("Enrollment with ID " + id + " not found"));

        // Validate allowed status transitions
        if ("COMPLETED".equalsIgnoreCase(enrollment.getStatus()) && !"COMPLETED".equalsIgnoreCase(status)) {
            throw new IllegalStateException("Invalid status transition: A completed enrollment cannot be transitioned to " + status);
        }
        if (!"COMPLETED".equalsIgnoreCase(status) && !"CANCELLED".equalsIgnoreCase(status) && !"PENDING_PAYMENT".equalsIgnoreCase(status)) {
            throw new IllegalArgumentException("Invalid enrollment status: " + status);
        }

        enrollment.setStatus(status);
        Enrollment updated = enrollmentRepository.save(enrollment);

        CourseDto course = null;
        try {
            course = courseClient.getCourseById(updated.getCourseId());
        } catch (Exception ignored) {
        }

        return EnrollmentResponse.builder()
                .id(updated.getId())
                .studentId(updated.getStudentId())
                .courseId(updated.getCourseId())
                .courseCode(course != null ? course.getCourseCode() : "CS" + updated.getCourseId())
                .courseTitle(course != null ? course.getTitle() : "Course Details")
                .coursePrice(course != null ? course.getPrice() : BigDecimal.ZERO)
                .status(updated.getStatus())
                .createdAt(updated.getCreatedAt())
                .build();
    }
}
