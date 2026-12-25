package ru.nes.modules.lesson.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LessonRequest(
        @NotBlank @Size(max = 300) String title,
        String content,
        @Size(max = 500) String videoUrl,
        @NotNull Long moduleId
) {
}