package ru.nes.modules.coursereview.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CourseReviewRequest(
        @NotNull @Min(1) @Max(5) Integer rating,
        String comment,
        @NotNull Long courseId,
        @NotNull Long studentId
) {
}