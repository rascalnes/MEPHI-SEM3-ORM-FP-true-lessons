package ru.nes.modules.quiz.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

public record QuizTakeRequest(
        @NotNull Long studentId,
        @NotNull Map<Long, List<Long>> answers
) {
}