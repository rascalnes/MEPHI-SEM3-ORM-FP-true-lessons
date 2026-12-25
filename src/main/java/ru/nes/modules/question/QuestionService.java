package ru.nes.modules.question;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nes.common.exception.NotFoundException;
import ru.nes.modules.question.dto.QuestionRequest;
import ru.nes.modules.question.dto.QuestionResponse;
import ru.nes.modules.quiz.Quiz;
import ru.nes.modules.quiz.QuizRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final QuizRepository quizRepository;

    @Transactional
    public QuestionResponse create(QuestionRequest request) {
        Quiz quiz = quizRepository.findById(request.quizId())
                .orElseThrow(() -> new NotFoundException("Quiz not found: " + request.quizId()));
        Question question = Question.builder()
                .text(request.text())
                .type(request.type())
                .quiz(quiz)
                .build();
        return QuestionResponse.from(questionRepository.save(question));
    }

    public List<QuestionResponse> list() {
        return questionRepository.findAll().stream().map(QuestionResponse::from).toList();
    }

    public QuestionResponse getById(Long id) {
        return QuestionResponse.from(findQuestion(id));
    }

    public List<QuestionResponse> listByQuiz(Long quizId) {
        return questionRepository.findByQuizId(quizId)
                .stream().map(QuestionResponse::from).toList();
    }

    @Transactional
    public QuestionResponse update(Long id, QuestionRequest request) {
        Question question = findQuestion(id);
        Quiz quiz = quizRepository.findById(request.quizId())
                .orElseThrow(() -> new NotFoundException("Quiz not found: " + request.quizId()));
        question.setText(request.text());
        question.setType(request.type());
        question.setQuiz(quiz);
        return QuestionResponse.from(question);
    }

    @Transactional
    public void delete(Long id) {
        if (!questionRepository.existsById(id)) {
            throw new NotFoundException("Question not found: " + id);
        }
        questionRepository.deleteById(id);
    }

    private Question findQuestion(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Question not found: " + id));
    }
}