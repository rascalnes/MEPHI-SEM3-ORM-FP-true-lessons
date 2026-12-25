package ru.nes.modules.quizsubmission.dto;

import ru.nes.modules.quizsubmission.QuizSubmission;

import java.time.OffsetDateTime;

public record QuizSubmissionResponse(
        Long id,
        Integer score,
        OffsetDateTime takenAt,
        Long quizId,
        Long studentId
) {
    public static QuizSubmissionResponse from(QuizSubmission submission) {
        return new QuizSubmissionResponse(
                submission.getId(),
                submission.getScore(),
                submission.getTakenAt(),
                submission.getQuiz().getId(),
                submission.getStudent().getId()
        );
    }
}