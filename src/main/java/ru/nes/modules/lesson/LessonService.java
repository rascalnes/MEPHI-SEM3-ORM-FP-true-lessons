package ru.nes.modules.lesson;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nes.common.exception.ConflictException;
import ru.nes.common.exception.NotFoundException;
import ru.nes.modules.assignment.Assignment;
import ru.nes.modules.assignment.AssignmentRepository;
import ru.nes.modules.lesson.dto.LessonRequest;
import ru.nes.modules.lesson.dto.LessonResponse;
import ru.nes.modules.module.Module;
import ru.nes.modules.module.ModuleRepository;
import ru.nes.modules.submission.SubmissionRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LessonService {

    private final LessonRepository lessonRepository;
    private final ModuleRepository moduleRepository;
    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;

    @Transactional
    public LessonResponse create(LessonRequest request) {
        Module module = moduleRepository.findById(request.moduleId())
                .orElseThrow(() -> new NotFoundException("Module not found: " + request.moduleId()));
        Lesson lesson = Lesson.builder()
                .title(request.title())
                .content(request.content())
                .videoUrl(request.videoUrl())
                .module(module)
                .build();
        return LessonResponse.from(lessonRepository.save(lesson));
    }

    public List<LessonResponse> list() {
        return lessonRepository.findAll().stream().map(LessonResponse::from).toList();
    }

    public LessonResponse getById(Long id) {
        return LessonResponse.from(findLesson(id));
    }

    public List<LessonResponse> listByModule(Long moduleId) {
        return lessonRepository.findByModuleId(moduleId)
                .stream().map(LessonResponse::from).toList();
    }

    @Transactional
    public LessonResponse update(Long id, LessonRequest request) {
        Lesson lesson = findLesson(id);
        Module module = moduleRepository.findById(request.moduleId())
                .orElseThrow(() -> new NotFoundException("Module not found: " + request.moduleId()));
        lesson.setTitle(request.title());
        lesson.setContent(request.content());
        lesson.setVideoUrl(request.videoUrl());
        lesson.setModule(module);
        return LessonResponse.from(lesson);
    }

    @Transactional
    public void delete(Long id) {
        Lesson lesson = findLesson(id);
        for (Assignment assignment : lesson.getAssignments()) {
            if (submissionRepository.existsByAssignmentId(assignment.getId())) {
                throw new ConflictException("Cannot delete lesson " + id + ": assignment " + assignment.getId() + " has submissions");
            }
        }
        lessonRepository.deleteById(id);
    }

    private Lesson findLesson(Long id) {
        return lessonRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Lesson not found: " + id));
    }
}