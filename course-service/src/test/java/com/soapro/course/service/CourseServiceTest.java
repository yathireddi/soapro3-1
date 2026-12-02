package com.soapro.course.service;

import com.soapro.course.dto.CourseDto;
import com.soapro.course.entity.Course;
import com.soapro.course.exception.CourseNotFoundException;
import com.soapro.course.exception.InsufficientSeatsException;
import com.soapro.course.repository.CourseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CourseService courseService;

    private Course sampleCourse;

    @BeforeEach
    void setUp() {
        sampleCourse = Course.builder()
                .id(1L)
                .courseCode("CS101")
                .title("Distributed Systems & Microservices")
                .instructor("Dr. Alan Turing")
                .totalSeats(30)
                .enrolledSeats(5)
                .availableSeats(25)
                .price(new BigDecimal("299.99"))
                .build();
    }

    @Test
    @DisplayName("Get All Courses - Returns Course List")
    void getAllCourses_ReturnsList() {
        when(courseRepository.findAll()).thenReturn(List.of(sampleCourse));

        List<CourseDto> result = courseService.getAllCourses();

        assertEquals(1, result.size());
        assertEquals("CS101", result.get(0).getCourseCode());
        assertEquals(25, result.get(0).getAvailableSeats());
        assertEquals(5, result.get(0).getEnrolledSeats());
    }

    @Test
    @DisplayName("Deduct Seat - Success with Atomic Decrement")
    void deductSeat_Success() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(sampleCourse));
        when(courseRepository.decrementAvailableSeatAndIncrementEnrolled(1L)).thenReturn(1);

        Course updatedCourse = Course.builder()
                .id(1L)
                .courseCode("CS101")
                .title("Distributed Systems & Microservices")
                .instructor("Dr. Alan Turing")
                .totalSeats(30)
                .enrolledSeats(6)
                .availableSeats(24)
                .price(new BigDecimal("299.99"))
                .build();
        when(courseRepository.findById(1L)).thenReturn(Optional.of(sampleCourse), Optional.of(updatedCourse));

        CourseDto result = courseService.deductSeat(1L);

        assertNotNull(result);
        assertEquals(24, result.getAvailableSeats());
        assertEquals(6, result.getEnrolledSeats());
        verify(courseRepository, times(1)).decrementAvailableSeatAndIncrementEnrolled(1L);
    }

    @Test
    @DisplayName("Deduct Seat - Concurrent Conflict (0 rows updated) Throws InsufficientSeatsException")
    void deductSeat_ConcurrentConflict_ThrowsException() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(sampleCourse));
        when(courseRepository.decrementAvailableSeatAndIncrementEnrolled(1L)).thenReturn(0);

        assertThrows(InsufficientSeatsException.class, () -> courseService.deductSeat(1L));
    }

    @Test
    @DisplayName("Deduct Seat - Course Full Throws InsufficientSeatsException")
    void deductSeat_CourseFull_ThrowsException() {
        Course fullCourse = Course.builder()
                .id(2L)
                .courseCode("CS102")
                .title("Cloud Native")
                .instructor("Prof. Grace Hopper")
                .totalSeats(25)
                .enrolledSeats(25)
                .availableSeats(0)
                .price(new BigDecimal("349.99"))
                .build();

        when(courseRepository.findById(2L)).thenReturn(Optional.of(fullCourse));

        assertThrows(InsufficientSeatsException.class, () -> courseService.deductSeat(2L));
        verify(courseRepository, never()).decrementAvailableSeatAndIncrementEnrolled(2L);
    }

    @Test
    @DisplayName("Deduct Seat - Course Not Found Throws CourseNotFoundException")
    void deductSeat_NotFound_ThrowsException() {
        when(courseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CourseNotFoundException.class, () -> courseService.deductSeat(99L));
    }

    @Test
    @DisplayName("Release Seat - Success with Atomic Increment")
    void releaseSeat_Success() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(sampleCourse));
        when(courseRepository.incrementAvailableSeatAndDecrementEnrolled(1L)).thenReturn(1);

        Course releasedCourse = Course.builder()
                .id(1L)
                .courseCode("CS101")
                .title("Distributed Systems & Microservices")
                .instructor("Dr. Alan Turing")
                .totalSeats(30)
                .enrolledSeats(4)
                .availableSeats(26)
                .price(new BigDecimal("299.99"))
                .build();
        when(courseRepository.findById(1L)).thenReturn(Optional.of(sampleCourse), Optional.of(releasedCourse));

        CourseDto result = courseService.releaseSeat(1L);

        assertNotNull(result);
        assertEquals(26, result.getAvailableSeats());
        assertEquals(4, result.getEnrolledSeats());
        verify(courseRepository, times(1)).incrementAvailableSeatAndDecrementEnrolled(1L);
    }
}
