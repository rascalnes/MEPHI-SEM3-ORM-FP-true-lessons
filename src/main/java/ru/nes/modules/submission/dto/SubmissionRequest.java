package ru.nes.modules.submission.dto;

import jakarta.validation.constraints.NotNull;

public record SubmissionRequest(
        String content,
        @NotNull Long assignmentId,
        @NotNull Long studentId
) {
}