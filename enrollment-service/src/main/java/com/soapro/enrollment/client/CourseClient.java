package com.soapro.enrollment.client;

import com.soapro.enrollment.dto.CourseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient(name = "course-service")
public interface CourseClient {

    @GetMapping("/api/courses/{id}")
    CourseDto getCourseById(@PathVariable("id") Long id);

    @GetMapping("/api/courses/{id}/recommendations")
    java.util.List<CourseDto> getRecommendations(@PathVariable("id") Long id);

    @PutMapping("/api/courses/{id}/deduct-seat")
    CourseDto deductSeat(@PathVariable("id") Long id);

    @PutMapping("/api/courses/{id}/release-seat")
    CourseDto releaseSeat(@PathVariable("id") Long id);
}
