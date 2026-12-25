package ru.nes.modules.module.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ModuleRequest(
        @NotBlank @Size(max = 300) String title,
        @NotNull Integer orderIndex,
        String description,
        @NotNull Long courseId
) {
}