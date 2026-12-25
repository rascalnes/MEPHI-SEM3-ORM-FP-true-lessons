package ru.nes.modules.course.dto;

import ru.nes.modules.course.Course;
import ru.nes.modules.lesson.Lesson;
import ru.nes.modules.module.Module;

import java.util.List;

public record CourseStructureResponse(
        Long id,
        String title,
        String description,
        List<ModuleDto> modules
) {
    public static CourseStructureResponse from(Course course) {
        return new CourseStructureResponse(
                course.getId(),
                course.getTitle(),
                course.getDescription(),
                course.getModules().stream().map(ModuleDto::from).toList()
        );
    }

    public record ModuleDto(Long id, String title, Integer orderIndex, String description, List<LessonDto> lessons) {
        public static ModuleDto from(Module module) {
            return new ModuleDto(
                    module.getId(),
                    module.getTitle(),
                    module.getOrderIndex(),
                    module.getDescription(),
                    module.getLessons().stream().map(LessonDto::from).toList()
            );
        }
    }

    public record LessonDto(Long id, String title, String content, String videoUrl) {
        public static LessonDto from(Lesson lesson) {
            return new LessonDto(
                    lesson.getId(),
                    lesson.getTitle(),
                    lesson.getContent(),
                    lesson.getVideoUrl()
            );
        }
    }
}