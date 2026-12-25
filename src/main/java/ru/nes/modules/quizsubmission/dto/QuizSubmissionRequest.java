package ru.nes.modules.quizsubmission.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record QuizSubmissionRequest(
        @NotNull @Min(0) Integer score,
        @NotNull Long quizId,
        @NotNull Long studentId
) {
}