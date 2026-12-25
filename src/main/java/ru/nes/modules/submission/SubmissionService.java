package ru.nes.modules.submission;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nes.common.exception.ConflictException;
import ru.nes.common.exception.NotFoundException;
import ru.nes.common.exception.ValidationException;
import ru.nes.modules.assignment.Assignment;
import ru.nes.modules.assignment.AssignmentRepository;
import ru.nes.modules.submission.dto.GradeRequest;
import ru.nes.modules.submission.dto.SubmissionRequest;
import ru.nes.modules.submission.dto.SubmissionResponse;
import ru.nes.modules.user.User;
import ru.nes.modules.user.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;

    @Transactional
    public SubmissionResponse create(SubmissionRequest request) {
        Assignment assignment = assignmentRepository.findById(request.assignmentId())
                .orElseThrow(() -> new NotFoundException("Assignment not found: " + request.assignmentId()));
        User student = userRepository.findById(request.studentId())
                .orElseThrow(() -> new NotFoundException("Student not found: " + request.studentId()));
        if (student.getRole() != User.Role.STUDENT) {
            throw new ValidationException("User with id " + request.studentId() + " is not a STUDENT");
        }
        if (submissionRepository.existsByAssignmentIdAndStudentId(request.assignmentId(), request.studentId())) {
            throw new ConflictException("Student " + request.studentId()
                    + " already submitted assignment " + request.assignmentId());
        }
        Submission submission = Submission.builder()
                .content(request.content())
                .assignment(assignment)
                .student(student)
                .build();
        return SubmissionResponse.from(submissionRepository.save(submission));
    }

    public List<SubmissionResponse> list() {
        return submissionRepository.findAll().stream().map(SubmissionResponse::from).toList();
    }

    public SubmissionResponse getById(Long id) {
        return SubmissionResponse.from(findSubmission(id));
    }

    public List<SubmissionResponse> listByAssignment(Long assignmentId) {
        return submissionRepository.findByAssignmentId(assignmentId)
                .stream().map(SubmissionResponse::from).toList();
    }

    public List<SubmissionResponse> listByStudent(Long studentId) {
        return submissionRepository.findByStudentId(studentId)
                .stream().map(SubmissionResponse::from).toList();
    }

    @Transactional
    public SubmissionResponse grade(Long id, GradeRequest request) {
        Submission submission = findSubmission(id);
        Integer maxScore = submission.getAssignment().getMaxScore();
        if (request.score() > maxScore) {
            throw new ValidationException("Score " + request.score()
                    + " exceeds max score " + maxScore + " for assignment");
        }
        submission.setScore(request.score());
        submission.setFeedback(request.feedback());
        return SubmissionResponse.from(submission);
    }

    @Transactional
    public void delete(Long id) {
        if (!submissionRepository.existsById(id)) {
            throw new NotFoundException("Submission not found: " + id);
        }
        submissionRepository.deleteById(id);
    }

    private Submission findSubmission(Long id) {
        return submissionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Submission not found: " + id));
    }
}