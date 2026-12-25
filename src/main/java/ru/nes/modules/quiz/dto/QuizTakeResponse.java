package ru.nes.modules.quiz.dto;

import ru.nes.modules.quizsubmission.QuizSubmission;

import java.time.OffsetDateTime;
import java.util.Map;

public record QuizTakeResponse(
        Long quizSubmissionId,
        Long quizId,
        Long studentId,
        int score,
        int correct,
        int total,
        OffsetDateTime takenAt,
        Map<Long, Boolean> perQuestion
) {
    public static QuizTakeResponse from(QuizSubmission submission, int correct, int total,
                                        Map<Long, Boolean> perQuestion) {
        return new QuizTakeResponse(
                submission.getId(),
                submission.getQuiz().getId(),
                submission.getStudent().getId(),
                submission.getScore(),
                correct,
                total,
                submission.getTakenAt(),
                perQuestion
        );
    }
}