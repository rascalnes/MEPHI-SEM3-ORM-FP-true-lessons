package ru.nes.modules.assignment.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

public record AssignmentRequest(
        @NotBlank @Size(max = 300) String title,
        String description,
        OffsetDateTime dueDate,
        @Min(1) Integer maxScore,
        @NotNull Long lessonId
) {
}