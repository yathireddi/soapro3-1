package com.soapro.course.repository;

import com.soapro.course.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    Optional<Course> findByCourseCode(String courseCode);
    boolean existsByCourseCode(String courseCode);

    @Modifying
    @Query("UPDATE Course c SET c.availableSeats = c.availableSeats - 1, c.enrolledSeats = c.enrolledSeats + 1 WHERE c.id = :id AND c.availableSeats > 0")
    int decrementAvailableSeatAndIncrementEnrolled(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Course c SET c.availableSeats = c.availableSeats + 1, c.enrolledSeats = c.enrolledSeats - 1 WHERE c.id = :id AND c.enrolledSeats > 0")
    int incrementAvailableSeatAndDecrementEnrolled(@Param("id") Long id);
}
