package ru.nes.modules.quiz.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record QuizRequest(
        @NotBlank @Size(max = 300) String title,
        @Min(1) Integer timeLimitMinutes,
        @NotNull Long moduleId
) {
}