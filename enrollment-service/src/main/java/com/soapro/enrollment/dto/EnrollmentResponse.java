package com.soapro.enrollment.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class EnrollmentResponse {
    private Long id;
    private Long studentId;
    private Long courseId;
    private String courseCode;
    private String courseTitle;
    private BigDecimal coursePrice;
    private String status;
    private LocalDateTime createdAt;

    public EnrollmentResponse() {
    }

    public EnrollmentResponse(Long id, Long studentId, Long courseId, String courseCode, String courseTitle, BigDecimal coursePrice, String status, LocalDateTime createdAt) {
        this.id = id;
        this.studentId = studentId;
        this.courseId = courseId;
        this.courseCode = courseCode;
        this.courseTitle = courseTitle;
        this.coursePrice = coursePrice;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public BigDecimal getCoursePrice() {
        return coursePrice;
    }

    public void setCoursePrice(BigDecimal coursePrice) {
        this.coursePrice = coursePrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public static EnrollmentResponseBuilder builder() {
        return new EnrollmentResponseBuilder();
    }

    public static class EnrollmentResponseBuilder {
        private Long id;
        private Long studentId;
        private Long courseId;
        private String courseCode;
        private String courseTitle;
        private BigDecimal coursePrice;
        private String status;
        private LocalDateTime createdAt;

        public EnrollmentResponseBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public EnrollmentResponseBuilder studentId(Long studentId) {
            this.studentId = studentId;
            return this;
        }

        public EnrollmentResponseBuilder courseId(Long courseId) {
            this.courseId = courseId;
            return this;
        }

        public EnrollmentResponseBuilder courseCode(String courseCode) {
            this.courseCode = courseCode;
            return this;
        }

        public EnrollmentResponseBuilder courseTitle(String courseTitle) {
            this.courseTitle = courseTitle;
            return this;
        }

        public EnrollmentResponseBuilder coursePrice(BigDecimal coursePrice) {
            this.coursePrice = coursePrice;
            return this;
        }

        public EnrollmentResponseBuilder status(String status) {
            this.status = status;
            return this;
        }

        public EnrollmentResponseBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public EnrollmentResponse build() {
            return new EnrollmentResponse(id, studentId, courseId, courseCode, courseTitle, coursePrice, status, createdAt);
        }
    }
}
