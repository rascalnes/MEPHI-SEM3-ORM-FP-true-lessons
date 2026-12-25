package ru.nes.modules.question.dto;

import ru.nes.modules.question.Question;

public record QuestionResponse(
        Long id,
        String text,
        Question.Type type,
        Long quizId
) {
    public static QuestionResponse from(Question question) {
        return new QuestionResponse(
                question.getId(),
                question.getText(),
                question.getType(),
                question.getQuiz().getId()
        );
    }
}