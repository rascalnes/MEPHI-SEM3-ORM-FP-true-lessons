package ru.nes.modules.answeroption.dto;

import ru.nes.modules.answeroption.AnswerOption;

public record AnswerOptionResponse(
        Long id,
        String text,
        Boolean isCorrect,
        Long questionId
) {
    public static AnswerOptionResponse from(AnswerOption option) {
        return new AnswerOptionResponse(
                option.getId(),
                option.getText(),
                option.getIsCorrect(),
                option.getQuestion().getId()
        );
    }
}