package ru.nes.modules.quizsubmission;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.nes.modules.quizsubmission.dto.QuizSubmissionRequest;
import ru.nes.modules.quizsubmission.dto.QuizSubmissionResponse;

import java.util.List;

@RestController
@RequestMapping("/api/quiz-submissions")
@RequiredArgsConstructor
public class QuizSubmissionController {

    private final QuizSubmissionService quizSubmissionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuizSubmissionResponse create(@Valid @RequestBody QuizSubmissionRequest request) {
        return quizSubmissionService.create(request);
    }

    @GetMapping
    public List<QuizSubmissionResponse> list() {
        return quizSubmissionService.list();
    }

    @GetMapping("/{id}")
    public QuizSubmissionResponse getById(@PathVariable Long id) {
        return quizSubmissionService.getById(id);
    }

    @GetMapping("/by-quiz/{quizId}")
    public List<QuizSubmissionResponse> listByQuiz(@PathVariable Long quizId) {
        return quizSubmissionService.listByQuiz(quizId);
    }

    @GetMapping("/by-student/{studentId}")
    public List<QuizSubmissionResponse> listByStudent(@PathVariable Long studentId) {
        return quizSubmissionService.listByStudent(studentId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        quizSubmissionService.delete(id);
    }
}