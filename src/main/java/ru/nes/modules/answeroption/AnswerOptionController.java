package ru.nes.modules.answeroption;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.nes.modules.answeroption.dto.AnswerOptionRequest;
import ru.nes.modules.answeroption.dto.AnswerOptionResponse;

import java.util.List;

@RestController
@RequestMapping("/api/answer-options")
@RequiredArgsConstructor
public class AnswerOptionController {

    private final AnswerOptionService answerOptionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AnswerOptionResponse create(@Valid @RequestBody AnswerOptionRequest request) {
        return answerOptionService.create(request);
    }

    @GetMapping
    public List<AnswerOptionResponse> list() {
        return answerOptionService.list();
    }

    @GetMapping("/{id}")
    public AnswerOptionResponse getById(@PathVariable Long id) {
        return answerOptionService.getById(id);
    }

    @GetMapping("/by-question/{questionId}")
    public List<AnswerOptionResponse> listByQuestion(@PathVariable Long questionId) {
        return answerOptionService.listByQuestion(questionId);
    }

    @PutMapping("/{id}")
    public AnswerOptionResponse update(@PathVariable Long id, @Valid @RequestBody AnswerOptionRequest request) {
        return answerOptionService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        answerOptionService.delete(id);
    }
}