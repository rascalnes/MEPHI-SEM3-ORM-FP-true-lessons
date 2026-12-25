package ru.nes.modules.submission.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record GradeRequest(
        @NotNull @Min(0) Integer score,
        String feedback
) {
}