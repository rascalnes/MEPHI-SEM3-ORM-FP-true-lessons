package ru.nes.modules.answeroption.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AnswerOptionRequest(
        @NotBlank @Size(max = 500) String text,
        @NotNull Boolean isCorrect,
        @NotNull Long questionId
) {
}