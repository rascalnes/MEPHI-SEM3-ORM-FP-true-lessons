package ru.nes.modules.quiz;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nes.common.exception.ConflictException;
import ru.nes.common.exception.NotFoundException;
import ru.nes.modules.module.Module;
import ru.nes.modules.module.ModuleRepository;
import ru.nes.modules.quiz.dto.QuizRequest;
import ru.nes.modules.quiz.dto.QuizResponse;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuizService {

    private final QuizRepository quizRepository;
    private final ModuleRepository moduleRepository;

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
}