package ru.nes.modules.quiz;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nes.common.exception.ConflictException;
import ru.nes.common.exception.NotFoundException;
import ru.nes.modules.module.Module;
import ru.nes.modules.module.ModuleRepository;
import ru.nes.modules.question.QuestionRepository;
import ru.nes.modules.quiz.dto.QuizRequest;
import ru.nes.modules.quiz.dto.QuizResponse;
import ru.nes.modules.quizsubmission.QuizSubmissionRepository;
import ru.nes.modules.user.UserRepository;

import ru.nes.modules.answeroption.AnswerOption;
import ru.nes.modules.question.Question;
import ru.nes.modules.quiz.dto.QuizTakeRequest;
import ru.nes.modules.quiz.dto.QuizTakeResponse;
import ru.nes.modules.quizsubmission.QuizSubmission;
import ru.nes.modules.user.User;
import ru.nes.common.exception.ValidationException;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuizService {

    private final QuizRepository quizRepository;
    private final ModuleRepository moduleRepository;
    private final QuizSubmissionRepository quizSubmissionRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;

    @Transactional
    public QuizResponse create(QuizRequest request) {
        Module module = moduleRepository.findById(request.moduleId())
                .orElseThrow(() -> new NotFoundException("Module not found: " + request.moduleId()));
        if (quizRepository.existsByModuleId(request.moduleId())) {
            throw new ConflictException("Quiz already exists for module: " + request.moduleId());
        }
        Quiz quiz = Quiz.builder()
                .title(request.title())
                .timeLimitMinutes(request.timeLimitMinutes())
                .module(module)
                .build();
        return QuizResponse.from(quizRepository.save(quiz));
    }

    public List<QuizResponse> list() {
        return quizRepository.findAll().stream().map(QuizResponse::from).toList();
    }

    public QuizResponse getById(Long id) {
        return QuizResponse.from(findQuiz(id));
    }

    public QuizResponse getByModule(Long moduleId) {
        Quiz quiz = quizRepository.findByModuleId(moduleId)
                .orElseThrow(() -> new NotFoundException("Quiz not found for module: " + moduleId));
        return QuizResponse.from(quiz);
    }

    @Transactional
    public QuizResponse update(Long id, QuizRequest request) {
        Quiz quiz = findQuiz(id);
        Module module = moduleRepository.findById(request.moduleId())
                .orElseThrow(() -> new NotFoundException("Module not found: " + request.moduleId()));
        if (!quiz.getModule().getId().equals(request.moduleId())
                && quizRepository.existsByModuleId(request.moduleId())) {
            throw new ConflictException("Quiz already exists for module: " + request.moduleId());
        }
        quiz.setTitle(request.title());
        quiz.setTimeLimitMinutes(request.timeLimitMinutes());
        quiz.setModule(module);
        return QuizResponse.from(quiz);
    }

    @Transactional
    public void delete(Long id) {
        if (!quizRepository.existsById(id)) {
            throw new NotFoundException("Quiz not found: " + id);
        }
        quizRepository.deleteById(id);
    }

    private Quiz findQuiz(Long id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Quiz not found: " + id));
    }

    @Transactional
    public QuizTakeResponse take(Long quizId, QuizTakeRequest request) {
        Quiz quiz = findQuiz(quizId);
        User student = userRepository.findById(request.studentId())
                .orElseThrow(() -> new NotFoundException("Student not found: " + request.studentId()));
        if (student.getRole() != User.Role.STUDENT) {
            throw new ValidationException("User with id " + request.studentId() + " is not a STUDENT");
        }

        List<Question> questions = questionRepository.findByQuizId(quizId);
        if (questions.isEmpty()) {
            throw new ValidationException("Quiz " + quizId + " has no questions");
        }

        Map<Long, Boolean> perQuestion = new HashMap<>();
        int correct = 0;

        for (Question question : questions) {
            Set<Long> correctOptionIds = question.getOptions().stream()
                    .filter(AnswerOption::getIsCorrect)
                    .map(AnswerOption::getId)
                    .collect(Collectors.toSet());
            List<Long> chosen = request.answers().getOrDefault(question.getId(), List.of());
            Set<Long> chosenSet = new HashSet<>(chosen);

            boolean ok = switch (question.getType()) {
                case SINGLE_CHOICE -> chosenSet.size() == 1 && correctOptionIds.equals(chosenSet);
                case MULTIPLE_CHOICE -> correctOptionIds.equals(chosenSet);
            };

            perQuestion.put(question.getId(), ok);
            if (ok) {
                correct++;
            }
        }

        int total = questions.size();
        int score = (int) Math.round(100.0 * correct / total);

        QuizSubmission submission = QuizSubmission.builder()
                .score(score)
                .quiz(quiz)
                .student(student)
                .build();
        QuizSubmission saved = quizSubmissionRepository.save(submission);

        return QuizTakeResponse.from(saved, correct, total, perQuestion);
    }
}