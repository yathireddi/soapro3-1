package com.soapro.enrollment.dto;

import java.math.BigDecimal;

public class CourseDto {
    private Long id;
    private String courseCode;
    private String title;
    private String instructor;
    private Integer totalSeats;
    private Integer enrolledSeats;
    private Integer availableSeats;
    private BigDecimal price;

    public CourseDto() {
    }

    public CourseDto(Long id, String courseCode, String title, String instructor, Integer totalSeats, Integer enrolledSeats, Integer availableSeats, BigDecimal price) {
        this.id = id;
        this.courseCode = courseCode;
        this.title = title;
        this.instructor = instructor;
        this.totalSeats = totalSeats;
        this.enrolledSeats = enrolledSeats != null ? enrolledSeats : 0;
        this.availableSeats = availableSeats;
        this.price = price;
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
}
