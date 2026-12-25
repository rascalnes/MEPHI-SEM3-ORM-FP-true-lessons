package ru.nes.modules.coursereview.dto;

import ru.nes.modules.coursereview.CourseReview;

import java.time.OffsetDateTime;

public record CourseReviewResponse(
        Long id,
        Integer rating,
        String comment,
        OffsetDateTime createdAt,
        Long courseId,
        Long studentId
) {
    public static CourseReviewResponse from(CourseReview review) {
        return new CourseReviewResponse(
                review.getId(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt(),
                review.getCourse().getId(),
                review.getStudent().getId()
        );
    }
}