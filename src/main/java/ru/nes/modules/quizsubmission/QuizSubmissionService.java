package ru.nes.modules.quizsubmission;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nes.common.exception.NotFoundException;
import ru.nes.common.exception.ValidationException;
import ru.nes.modules.quiz.Quiz;
import ru.nes.modules.quiz.QuizRepository;
import ru.nes.modules.quizsubmission.dto.QuizSubmissionRequest;
import ru.nes.modules.quizsubmission.dto.QuizSubmissionResponse;
import ru.nes.modules.user.User;
import ru.nes.modules.user.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuizSubmissionService {

    private final QuizSubmissionRepository quizSubmissionRepository;
    private final QuizRepository quizRepository;
    private final UserRepository userRepository;

    @Transactional
    public QuizSubmissionResponse create(QuizSubmissionRequest request) {
        Quiz quiz = quizRepository.findById(request.quizId())
                .orElseThrow(() -> new NotFoundException("Quiz not found: " + request.quizId()));
        User student = userRepository.findById(request.studentId())
                .orElseThrow(() -> new NotFoundException("Student not found: " + request.studentId()));
        if (student.getRole() != User.Role.STUDENT) {
            throw new ValidationException("User with id " + request.studentId() + " is not a STUDENT");
        }
        QuizSubmission submission = QuizSubmission.builder()
                .score(request.score())
                .quiz(quiz)
                .student(student)
                .build();
        return QuizSubmissionResponse.from(quizSubmissionRepository.save(submission));
    }

    public List<QuizSubmissionResponse> list() {
        return quizSubmissionRepository.findAll().stream().map(QuizSubmissionResponse::from).toList();
    }

    public QuizSubmissionResponse getById(Long id) {
        return QuizSubmissionResponse.from(findSubmission(id));
    }

    public List<QuizSubmissionResponse> listByQuiz(Long quizId) {
        return quizSubmissionRepository.findByQuizId(quizId)
                .stream().map(QuizSubmissionResponse::from).toList();
    }

    public List<QuizSubmissionResponse> listByStudent(Long studentId) {
        return quizSubmissionRepository.findByStudentId(studentId)
                .stream().map(QuizSubmissionResponse::from).toList();
    }

    @Transactional
    public void delete(Long id) {
        if (!quizSubmissionRepository.existsById(id)) {
            throw new NotFoundException("QuizSubmission not found: " + id);
        }
        quizSubmissionRepository.deleteById(id);
    }

    private QuizSubmission findSubmission(Long id) {
        return quizSubmissionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("QuizSubmission not found: " + id));
    }
}