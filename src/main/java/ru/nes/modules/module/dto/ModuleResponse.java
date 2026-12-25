package ru.nes.modules.module.dto;

import ru.nes.modules.module.Module;

public record ModuleResponse(
        Long id,
        String title,
        Integer orderIndex,
        String description,
        Long courseId,
        Long quizId
) {
    public static ModuleResponse from(Module module) {
        return new ModuleResponse(
                module.getId(),
                module.getTitle(),
                module.getOrderIndex(),
                module.getDescription(),
                module.getCourse().getId(),
                module.getQuiz() != null ? module.getQuiz().getId() : null
        );
    }
}