package ru.nes.modules.quiz;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.nes.modules.quiz.dto.QuizRequest;
import ru.nes.modules.quiz.dto.QuizResponse;
import ru.nes.modules.quiz.dto.QuizTakeRequest;
import ru.nes.modules.quiz.dto.QuizTakeResponse;

import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuizResponse create(@Valid @RequestBody QuizRequest request) {
        return quizService.create(request);
    }

    @GetMapping
    public List<QuizResponse> list() {
        return quizService.list();
    }

    @GetMapping("/{id}")
    public QuizResponse getById(@PathVariable Long id) {
        return quizService.getById(id);
    }

    @GetMapping("/by-module/{moduleId}")
    public QuizResponse getByModule(@PathVariable Long moduleId) {
        return quizService.getByModule(moduleId);
    }

    @PutMapping("/{id}")
    public QuizResponse update(@PathVariable Long id, @Valid @RequestBody QuizRequest request) {
        return quizService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        quizService.delete(id);
    }

    @PostMapping("/{quizId}/take")
    @ResponseStatus(HttpStatus.CREATED)
    public QuizTakeResponse take(@PathVariable Long quizId, @Valid @RequestBody QuizTakeRequest request) {
        return quizService.take(quizId, request);
    }
}