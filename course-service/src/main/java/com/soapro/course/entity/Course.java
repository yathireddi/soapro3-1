package com.soapro.course.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_code", nullable = false, unique = true, length = 20)
    private String courseCode;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 100)
    private String instructor;

    @Column(name = "total_seats", nullable = false)
    private Integer totalSeats;

    @Column(name = "enrolled_seats", nullable = false)
    private Integer enrolledSeats;

    @Column(name = "available_seats", nullable = false)
    private Integer availableSeats;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public Course() {
    }

    public Course(Long id, String courseCode, String title, String instructor, Integer totalSeats, Integer enrolledSeats, Integer availableSeats, BigDecimal price, LocalDateTime createdAt) {
        this.id = id;
        this.courseCode = courseCode;
        this.title = title;
        this.instructor = instructor;
        this.totalSeats = totalSeats;
        this.enrolledSeats = enrolledSeats != null ? enrolledSeats : 0;
        this.availableSeats = availableSeats;
        this.price = price;
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.enrolledSeats == null) {
            this.enrolledSeats = 0;
        }
        if (this.availableSeats == null && this.totalSeats != null) {
            this.availableSeats = this.totalSeats - this.enrolledSeats;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getInstructor() {
        return instructor;
    }

    public void setInstructor(String instructor) {
        this.instructor = instructor;
    }

    public Integer getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(Integer totalSeats) {
        this.totalSeats = totalSeats;
    }

    public Integer getEnrolledSeats() {
        return enrolledSeats;
    }

    public void setEnrolledSeats(Integer enrolledSeats) {
        this.enrolledSeats = enrolledSeats;
    }

    public Integer getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(Integer availableSeats) {
        this.availableSeats = availableSeats;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public static CourseBuilder builder() {
        return new CourseBuilder();
    }

    public static class CourseBuilder {
        private Long id;
        private String courseCode;
        private String title;
        private String instructor;
        private Integer totalSeats;
        private Integer enrolledSeats;
        private Integer availableSeats;
        private BigDecimal price;
        private LocalDateTime createdAt;

        public CourseBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public CourseBuilder courseCode(String courseCode) {
            this.courseCode = courseCode;
            return this;
        }

        public CourseBuilder title(String title) {
            this.title = title;
            return this;
        }

        public CourseBuilder instructor(String instructor) {
            this.instructor = instructor;
            return this;
        }

        public CourseBuilder totalSeats(Integer totalSeats) {
            this.totalSeats = totalSeats;
            return this;
        }

        public CourseBuilder enrolledSeats(Integer enrolledSeats) {
            this.enrolledSeats = enrolledSeats;
            return this;
        }

        public CourseBuilder availableSeats(Integer availableSeats) {
            this.availableSeats = availableSeats;
            return this;
        }

        public CourseBuilder price(BigDecimal price) {
            this.price = price;
            return this;
        }

        public CourseBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Course build() {
            return new Course(id, courseCode, title, instructor, totalSeats, enrolledSeats, availableSeats, price, createdAt);
        }
    }
}
