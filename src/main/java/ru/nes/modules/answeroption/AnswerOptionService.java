package ru.nes.modules.answeroption;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nes.common.exception.NotFoundException;
import ru.nes.modules.answeroption.dto.AnswerOptionRequest;
import ru.nes.modules.answeroption.dto.AnswerOptionResponse;
import ru.nes.modules.question.Question;
import ru.nes.modules.question.QuestionRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnswerOptionService {

    private final AnswerOptionRepository answerOptionRepository;
    private final QuestionRepository questionRepository;

    @Transactional
    public AnswerOptionResponse create(AnswerOptionRequest request) {
        Question question = questionRepository.findById(request.questionId())
                .orElseThrow(() -> new NotFoundException("Question not found: " + request.questionId()));
        AnswerOption option = AnswerOption.builder()
                .text(request.text())
                .isCorrect(request.isCorrect())
                .question(question)
                .build();
        return AnswerOptionResponse.from(answerOptionRepository.save(option));
    }

    public List<AnswerOptionResponse> list() {
        return answerOptionRepository.findAll().stream().map(AnswerOptionResponse::from).toList();
    }

    public AnswerOptionResponse getById(Long id) {
        return AnswerOptionResponse.from(findOption(id));
    }

    public List<AnswerOptionResponse> listByQuestion(Long questionId) {
        return answerOptionRepository.findByQuestionId(questionId)
                .stream().map(AnswerOptionResponse::from).toList();
    }

    @Transactional
    public AnswerOptionResponse update(Long id, AnswerOptionRequest request) {
        AnswerOption option = findOption(id);
        Question question = questionRepository.findById(request.questionId())
                .orElseThrow(() -> new NotFoundException("Question not found: " + request.questionId()));
        option.setText(request.text());
        option.setIsCorrect(request.isCorrect());
        option.setQuestion(question);
        return AnswerOptionResponse.from(option);
    }

    @Transactional
    public void delete(Long id) {
        if (!answerOptionRepository.existsById(id)) {
            throw new NotFoundException("AnswerOption not found: " + id);
        }
        answerOptionRepository.deleteById(id);
    }

    private AnswerOption findOption(Long id) {
        return answerOptionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("AnswerOption not found: " + id));
    }
}