package ru.nes.modules.quiz;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.nes.common.exception.NotFoundException;
import ru.nes.common.exception.ValidationException;
import ru.nes.modules.answeroption.AnswerOption;
import ru.nes.modules.module.ModuleRepository;
import ru.nes.modules.question.Question;
import ru.nes.modules.question.QuestionRepository;
import ru.nes.modules.quiz.dto.QuizTakeRequest;
import ru.nes.modules.quiz.dto.QuizTakeResponse;
import ru.nes.modules.quizsubmission.QuizSubmission;
import ru.nes.modules.quizsubmission.QuizSubmissionRepository;
import ru.nes.modules.user.User;
import ru.nes.modules.user.UserRepository;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

    @Mock QuizRepository quizRepository;
    @Mock ModuleRepository moduleRepository;
    @Mock QuizSubmissionRepository quizSubmissionRepository;
    @Mock QuestionRepository questionRepository;
    @Mock UserRepository userRepository;

    @InjectMocks QuizService quizService;

    private User student() {
        return User.builder().id(2L).name("S").email("s@x.com").role(User.Role.STUDENT).build();
    }

    private Quiz quiz() {
        return Quiz.builder().id(1L).title("Q").build();
    }

    private AnswerOption opt(Long id, boolean correct) {
        return AnswerOption.builder().id(id).text("t" + id).isCorrect(correct).build();
    }

    private Question question(Long id, Question.Type type, List<AnswerOption> options) {
        Question q = Question.builder().id(id).text("q" + id).type(type).build();
        q.setOptions(options);
        return q;
    }

    @Test
    void take_allCorrect_scores100() {
        when(quizRepository.findById(1L)).thenReturn(java.util.Optional.of(quiz()));
        when(userRepository.findById(2L)).thenReturn(java.util.Optional.of(student()));
        when(questionRepository.findByQuizId(1L)).thenReturn(List.of(
                question(10L, Question.Type.SINGLE_CHOICE, List.of(opt(100L, true), opt(101L, false))),
                question(11L, Question.Type.SINGLE_CHOICE, List.of(opt(110L, false), opt(111L, true)))
        ));
        when(quizSubmissionRepository.save(any(QuizSubmission.class)))
                .thenAnswer(inv -> {
                    QuizSubmission s = inv.getArgument(0);
                    s.setId(99L);
                    return s;
                });

        QuizTakeRequest req = new QuizTakeRequest(2L, Map.of(
                10L, List.of(100L),
                11L, List.of(111L)
        ));

        QuizTakeResponse resp = quizService.take(1L, req);

        assertThat(resp.score()).isEqualTo(100);
        assertThat(resp.correct()).isEqualTo(2);
        assertThat(resp.total()).isEqualTo(2);
        assertThat(resp.perQuestion()).containsEntry(10L, true).containsEntry(11L, true);
    }

    @Test
    void take_halfCorrect_scores50() {
        when(quizRepository.findById(1L)).thenReturn(java.util.Optional.of(quiz()));
        when(userRepository.findById(2L)).thenReturn(java.util.Optional.of(student()));
        when(questionRepository.findByQuizId(1L)).thenReturn(List.of(
                question(10L, Question.Type.SINGLE_CHOICE, List.of(opt(100L, true), opt(101L, false))),
                question(11L, Question.Type.SINGLE_CHOICE, List.of(opt(110L, false), opt(111L, true)))
        ));
        when(quizSubmissionRepository.save(any(QuizSubmission.class))).thenAnswer(inv -> inv.getArgument(0));

        QuizTakeRequest req = new QuizTakeRequest(2L, Map.of(
                10L, List.of(100L),
                11L, List.of(110L)
        ));

        QuizTakeResponse resp = quizService.take(1L, req);

        assertThat(resp.score()).isEqualTo(50);
        assertThat(resp.correct()).isEqualTo(1);
        assertThat(resp.total()).isEqualTo(2);
    }

    @Test
    void take_multipleChoice_requiresExactSet() {
        when(quizRepository.findById(1L)).thenReturn(java.util.Optional.of(quiz()));
        when(userRepository.findById(2L)).thenReturn(java.util.Optional.of(student()));
        when(questionRepository.findByQuizId(1L)).thenReturn(List.of(
                question(10L, Question.Type.MULTIPLE_CHOICE,
                        List.of(opt(100L, true), opt(101L, true), opt(102L, false)))
        ));
        when(quizSubmissionRepository.save(any(QuizSubmission.class))).thenAnswer(inv -> inv.getArgument(0));

        QuizTakeResponse wrong = quizService.take(1L,
                new QuizTakeRequest(2L, Map.of(10L, List.of(100L))));
        assertThat(wrong.score()).isEqualTo(0);
        assertThat(wrong.correct()).isEqualTo(0);

        QuizTakeResponse right = quizService.take(1L,
                new QuizTakeRequest(2L, Map.of(10L, List.of(100L, 101L))));
        assertThat(right.score()).isEqualTo(100);
        assertThat(right.correct()).isEqualTo(1);
    }

    @Test
    void take_notStudent_throwsValidation() {
        when(quizRepository.findById(1L)).thenReturn(java.util.Optional.of(quiz()));
        User teacher = User.builder().id(3L).name("T").email("t@x.com").role(User.Role.TEACHER).build();
        when(userRepository.findById(3L)).thenReturn(java.util.Optional.of(teacher));

        assertThatThrownBy(() -> quizService.take(1L, new QuizTakeRequest(3L, Map.of())))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("not a STUDENT");
    }

    @Test
    void take_quizNotFound_throwsNotFound() {
        when(quizRepository.findById(999L)).thenReturn(java.util.Optional.empty());
        assertThatThrownBy(() -> quizService.take(999L, new QuizTakeRequest(2L, Map.of())))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Quiz not found");
    }

    @Test
    void take_noQuestions_throwsValidation() {
        when(quizRepository.findById(1L)).thenReturn(java.util.Optional.of(quiz()));
        when(userRepository.findById(2L)).thenReturn(java.util.Optional.of(student()));
        when(questionRepository.findByQuizId(1L)).thenReturn(List.of());

        assertThatThrownBy(() -> quizService.take(1L, new QuizTakeRequest(2L, Map.of())))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("no questions");
    }
}