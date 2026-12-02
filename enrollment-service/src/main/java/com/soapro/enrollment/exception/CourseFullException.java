package com.soapro.enrollment.exception;

import com.soapro.enrollment.dto.CourseDto;
import java.util.List;

public class CourseFullException extends RuntimeException {
    private final Long courseId;
    private final List<CourseDto> recommendations;
    private final boolean recommendationsAvailable;

    public CourseFullException(Long courseId, List<CourseDto> recommendations, boolean recommendationsAvailable) {
        super("Course is full. Consider these alternative courses.");
        this.courseId = courseId;
        this.recommendations = recommendations == null ? List.of() : recommendations;
        this.recommendationsAvailable = recommendationsAvailable;
    }

    public Long getCourseId() { return courseId; }
    public List<CourseDto> getRecommendations() { return recommendations; }
    public boolean isRecommendationsAvailable() { return recommendationsAvailable; }
}
