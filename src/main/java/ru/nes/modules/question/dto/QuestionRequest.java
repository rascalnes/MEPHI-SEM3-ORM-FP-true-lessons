package ru.nes.modules.question.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ru.nes.modules.question.Question;

public record QuestionRequest(
        @NotBlank String text,
        @NotNull Question.Type type,
        @NotNull Long quizId
) {
}