package com.soapro.course.service;

import com.soapro.course.dto.CourseDto;
import com.soapro.course.entity.Course;
import com.soapro.course.exception.CourseNotFoundException;
import com.soapro.course.exception.InsufficientSeatsException;
import com.soapro.course.repository.CourseRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseService {

    private final CourseRepository courseRepository;

    @Autowired
    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @PostConstruct
    public void initData() {
        if (courseRepository.count() == 0) {
            courseRepository.save(Course.builder()
                    .courseCode("CS101")
                    .title("Distributed Systems & Microservices")
                    .instructor("Dr. Alan Turing")
                    .totalSeats(30)
                    .enrolledSeats(0)
                    .availableSeats(30)
                    .price(new BigDecimal("299.99"))
                    .build());

            courseRepository.save(Course.builder()
                    .courseCode("CS102")
                    .title("Cloud Native Architecture")
                    .instructor("Prof. Grace Hopper")
                    .totalSeats(25)
                    .enrolledSeats(0)
                    .availableSeats(25)
                    .price(new BigDecimal("349.99"))
                    .build());

            courseRepository.save(Course.builder()
                    .courseCode("CS103")
                    .title("Database Management Systems")
                    .instructor("Dr. Edgar Codd")
                    .totalSeats(40)
                    .enrolledSeats(0)
                    .availableSeats(40)
                    .price(new BigDecimal("199.99"))
                    .build());
        }
    }

    public List<CourseDto> getAllCourses() {
        return courseRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public CourseDto getCourseById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException("Course with ID " + id + " not found"));
        return mapToDto(course);
    }

    public CourseDto createCourse(CourseDto dto) {
        int total = dto.getTotalSeats() != null ? dto.getTotalSeats() : 30;
        int enrolled = dto.getEnrolledSeats() != null ? dto.getEnrolledSeats() : 0;
        int available = total - enrolled;

        if (total <= 0 || available < 0) {
            throw new IllegalArgumentException("Total seats must be positive and available seats cannot be negative");
        }

        Course course = Course.builder()
                .courseCode(dto.getCourseCode())
                .title(dto.getTitle())
                .instructor(dto.getInstructor())
                .totalSeats(total)
                .enrolledSeats(enrolled)
                .availableSeats(available)
                .price(dto.getPrice())
                .build();

        Course saved = courseRepository.save(course);
        return mapToDto(saved);
    }

    @Transactional
    public CourseDto updateCourse(Long id, CourseDto dto) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException("Course with ID " + id + " not found"));

        if (dto.getCourseCode() != null && !dto.getCourseCode().trim().isEmpty()) {
            course.setCourseCode(dto.getCourseCode().trim());
        }
        if (dto.getTitle() != null && !dto.getTitle().trim().isEmpty()) {
            course.setTitle(dto.getTitle().trim());
        }
        if (dto.getInstructor() != null && !dto.getInstructor().trim().isEmpty()) {
            course.setInstructor(dto.getInstructor().trim());
        }
        if (dto.getPrice() != null) {
            if (dto.getPrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Course price cannot be negative");
            }
            course.setPrice(dto.getPrice());
        }
        if (dto.getTotalSeats() != null) {
            if (dto.getTotalSeats() <= 0 || dto.getTotalSeats() < course.getEnrolledSeats()) {
                throw new IllegalArgumentException("Total seats must be positive and cannot be less than enrolled seats");
            }
            course.setTotalSeats(dto.getTotalSeats());
            course.setAvailableSeats(dto.getTotalSeats() - course.getEnrolledSeats());
        }

        return mapToDto(courseRepository.save(course));
    }

    @Transactional
    public void deleteCourse(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException("Course with ID " + id + " not found"));
        if (course.getEnrolledSeats() != null && course.getEnrolledSeats() > 0) {
            throw new IllegalArgumentException("Cannot delete a course while students are enrolled");
        }
        courseRepository.delete(course);
    }

    @Transactional
    public CourseDto deductSeat(Long id) {
        Course existing = courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException("Course with ID " + id + " not found"));

        if (existing.getAvailableSeats() <= 0) {
            throw new InsufficientSeatsException("Course " + existing.getCourseCode() + " is full. No available seats.");
        }

        int updatedRows = courseRepository.decrementAvailableSeatAndIncrementEnrolled(id);
        if (updatedRows == 0) {
            throw new InsufficientSeatsException("Course " + existing.getCourseCode() + " is full. Concurrent reservation failed.");
        }

        Course updated = courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException("Course with ID " + id + " not found"));
        return mapToDto(updated);
    }

    @Transactional
    public CourseDto releaseSeat(Long id) {
        courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException("Course with ID " + id + " not found"));

        courseRepository.incrementAvailableSeatAndDecrementEnrolled(id);

        Course updated = courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException("Course with ID " + id + " not found"));
        return mapToDto(updated);
    }

    // Recommend alternatives only when the preferred course is full.
    @Transactional(readOnly = true)
    public List<CourseDto> recommendAlternatives(Long id) {
        Course preferred = courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException("Course with ID " + id + " not found"));
        if (preferred.getAvailableSeats() > 0) {
            return java.util.Collections.emptyList();
        }
        return courseRepository.findAll().stream()
                .filter(c -> !id.equals(c.getId()) && c.getAvailableSeats() != null && c.getAvailableSeats() > 0)
                .sorted(java.util.Comparator.<Course>comparingDouble(c -> recommendationScore(preferred, c)).reversed()
                        .thenComparing(java.util.Comparator.comparingInt((Course c) -> c.getAvailableSeats()).reversed())
                        .thenComparing(Course::getId))
                .limit(5)
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private java.util.Set<String> titleWords(String title) {
        java.util.Set<String> words = new java.util.HashSet<>(java.util.Arrays.asList(
                (title == null ? "" : title).toLowerCase(java.util.Locale.ROOT).split("[^a-z0-9]+")));
        words.removeAll(java.util.Arrays.asList("", "and", "the", "of", "to", "in", "for", "a", "an"));
        return words;
    }

    private String coursePrefix(String code) {
        return code == null ? "" : code.trim().toUpperCase(java.util.Locale.ROOT).replaceFirst("[^A-Z].*$", "");
    }

    private double recommendationScore(Course preferred, Course candidate) {
        java.util.Set<String> first = titleWords(preferred.getTitle());
        java.util.Set<String> second = titleWords(candidate.getTitle());
        java.util.Set<String> union = new java.util.HashSet<>(first);
        union.addAll(second);
        first.retainAll(second);
        double titleScore = union.isEmpty() ? 0 : (double) first.size() / union.size();
        String prefix = coursePrefix(preferred.getCourseCode());
        double codeScore = !prefix.isEmpty() && prefix.equals(coursePrefix(candidate.getCourseCode())) ? 1 : 0;
        double priceScore = 0;
        if (preferred.getPrice() != null && candidate.getPrice() != null) {
            double a = preferred.getPrice().doubleValue();
            double b = candidate.getPrice().doubleValue();
            priceScore = 1 - Math.min(1, Math.abs(a - b) / Math.max(1, Math.max(Math.abs(a), Math.abs(b))));
        }
        return 0.60 * titleScore + 0.25 * codeScore + 0.15 * priceScore;
    }

    private CourseDto mapToDto(Course course) {
        return CourseDto.builder()
                .id(course.getId())
                .courseCode(course.getCourseCode())
                .title(course.getTitle())
                .instructor(course.getInstructor())
                .totalSeats(course.getTotalSeats())
                .enrolledSeats(course.getEnrolledSeats())
                .availableSeats(course.getAvailableSeats())
                .price(course.getPrice())
                .build();
    }
}
