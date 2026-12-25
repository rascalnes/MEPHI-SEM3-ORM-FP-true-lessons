package ru.nes.modules.quiz.dto;

import ru.nes.modules.quiz.Quiz;

public record QuizResponse(
        Long id,
        String title,
        Integer timeLimitMinutes,
        Long moduleId
) {
    public static QuizResponse from(Quiz quiz) {
        return new QuizResponse(
                quiz.getId(),
                quiz.getTitle(),
                quiz.getTimeLimitMinutes(),
                quiz.getModule().getId()
        );
    }
}