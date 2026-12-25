package ru.nes.modules.assignment;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nes.common.exception.ConflictException;
import ru.nes.common.exception.NotFoundException;
import ru.nes.modules.assignment.dto.AssignmentRequest;
import ru.nes.modules.assignment.dto.AssignmentResponse;
import ru.nes.modules.lesson.Lesson;
import ru.nes.modules.lesson.LessonRepository;
import ru.nes.modules.submission.SubmissionRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final LessonRepository lessonRepository;
    private final SubmissionRepository submissionRepository;

    @Transactional
    public AssignmentResponse create(AssignmentRequest request) {
        Lesson lesson = lessonRepository.findById(request.lessonId())
                .orElseThrow(() -> new NotFoundException("Lesson not found: " + request.lessonId()));
        Assignment assignment = Assignment.builder()
                .title(request.title())
                .description(request.description())
                .dueDate(request.dueDate())
                .maxScore(request.maxScore() != null ? request.maxScore() : 100)
                .lesson(lesson)
                .build();
        return AssignmentResponse.from(assignmentRepository.save(assignment));
    }

    public List<AssignmentResponse> list() {
        return assignmentRepository.findAll().stream().map(AssignmentResponse::from).toList();
    }

    public AssignmentResponse getById(Long id) {
        return AssignmentResponse.from(findAssignment(id));
    }

    public List<AssignmentResponse> listByLesson(Long lessonId) {
        return assignmentRepository.findByLessonId(lessonId)
                .stream().map(AssignmentResponse::from).toList();
    }

    @Transactional
    public AssignmentResponse update(Long id, AssignmentRequest request) {
        Assignment assignment = findAssignment(id);
        Lesson lesson = lessonRepository.findById(request.lessonId())
                .orElseThrow(() -> new NotFoundException("Lesson not found: " + request.lessonId()));
        assignment.setTitle(request.title());
        assignment.setDescription(request.description());
        assignment.setDueDate(request.dueDate());
        assignment.setMaxScore(request.maxScore() != null ? request.maxScore() : 100);
        assignment.setLesson(lesson);
        return AssignmentResponse.from(assignment);
    }

    @Transactional
    public void delete(Long id) {
        if (!assignmentRepository.existsById(id)) {
            throw new NotFoundException("Assignment not found: " + id);
        }
        if (submissionRepository.existsByAssignmentId(id)) {
            throw new ConflictException("Cannot delete assignment " + id + ": there are submissions");
        }
        assignmentRepository.deleteById(id);
    }

    private Assignment findAssignment(Long id) {
        return assignmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Assignment not found: " + id));
    }
}