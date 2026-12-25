package ru.nes.modules.course.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Set;

public record CourseRequest(
        @NotBlank @Size(max = 300) String title,
        String description,
        Integer duration,
        LocalDate startDate,
        @NotNull Long teacherId,
        Long categoryId,
        Set<Long> tagIds
) {
}