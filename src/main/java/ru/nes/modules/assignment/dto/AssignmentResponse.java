package ru.nes.modules.assignment.dto;

import ru.nes.modules.assignment.Assignment;

import java.time.OffsetDateTime;

public record AssignmentResponse(
        Long id,
        String title,
        String description,
        OffsetDateTime dueDate,
        Integer maxScore,
        Long lessonId
) {
    public static AssignmentResponse from(Assignment assignment) {
        return new AssignmentResponse(
                assignment.getId(),
                assignment.getTitle(),
                assignment.getDescription(),
                assignment.getDueDate(),
                assignment.getMaxScore(),
                assignment.getLesson().getId()
        );
    }
}