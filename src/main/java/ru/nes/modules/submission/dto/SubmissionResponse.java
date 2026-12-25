package ru.nes.modules.submission.dto;

import ru.nes.modules.submission.Submission;

import java.time.OffsetDateTime;

public record SubmissionResponse(
        Long id,
        String content,
        OffsetDateTime submittedAt,
        Integer score,
        String feedback,
        Long assignmentId,
        Long studentId
) {
    public static SubmissionResponse from(Submission submission) {
        return new SubmissionResponse(
                submission.getId(),
                submission.getContent(),
                submission.getSubmittedAt(),
                submission.getScore(),
                submission.getFeedback(),
                submission.getAssignment().getId(),
                submission.getStudent().getId()
        );
    }
}