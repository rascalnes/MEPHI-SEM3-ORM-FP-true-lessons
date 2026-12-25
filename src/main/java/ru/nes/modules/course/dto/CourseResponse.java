package ru.nes.modules.course.dto;

import ru.nes.modules.course.Course;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

public record CourseResponse(
        Long id,
        String title,
        String description,
        Integer duration,
        LocalDate startDate,
        Long teacherId,
        Long categoryId,
        Set<Long> tagIds
) {
    public static CourseResponse from(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getTitle(),
                course.getDescription(),
                course.getDuration(),
                course.getStartDate(),
                course.getTeacher().getId(),
                course.getCategory() != null ? course.getCategory().getId() : null,
                course.getTags().stream().map(t -> t.getId()).collect(Collectors.toSet())
        );
    }
}