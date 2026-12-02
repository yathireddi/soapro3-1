package com.soapro.course.controller;

import com.soapro.course.dto.CourseDto;
import com.soapro.course.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    @Autowired
    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public ResponseEntity<List<CourseDto>> getAllCourses() {
        return ResponseEntity.ok(courseService.getAllCourses());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseDto> getCourseById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(courseService.getCourseById(id));
    }

    @GetMapping("/{id}/recommendations")
    public ResponseEntity<List<CourseDto>> recommendAlternatives(@PathVariable("id") Long id) {
        return ResponseEntity.ok(courseService.recommendAlternatives(id));
    }

    private void requireAdmin(String role, String gatewayAuth) {
        if (!"soapro-gateway-verified-token".equals(gatewayAuth)) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.UNAUTHORIZED, "Request must pass through the API Gateway");
        }
        if (!"ROLE_ADMIN".equals(role) && !"ADMIN".equals(role)) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN, "Admin role required");
        }
    }

    @PostMapping
    public ResponseEntity<CourseDto> createCourse(@RequestBody CourseDto dto, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestHeader(value = "X-Gateway-Auth", required = false) String gatewayAuth) {
        requireAdmin(role, gatewayAuth);
        return ResponseEntity.status(HttpStatus.CREATED).body(courseService.createCourse(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourseDto> updateCourse(@PathVariable("id") Long id, @RequestBody CourseDto dto, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestHeader(value = "X-Gateway-Auth", required = false) String gatewayAuth) {
        requireAdmin(role, gatewayAuth);
        return ResponseEntity.ok(courseService.updateCourse(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable("id") Long id, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestHeader(value = "X-Gateway-Auth", required = false) String gatewayAuth) {
        requireAdmin(role, gatewayAuth);
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/deduct-seat")
    public ResponseEntity<CourseDto> deductSeat(@PathVariable("id") Long id) {
        return ResponseEntity.ok(courseService.deductSeat(id));
    }

    @PutMapping("/{id}/release-seat")
    public ResponseEntity<CourseDto> releaseSeat(@PathVariable("id") Long id) {
        return ResponseEntity.ok(courseService.releaseSeat(id));
    }
}
