package ru.nes.modules.submission;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.nes.common.exception.ConflictException;
import ru.nes.common.exception.NotFoundException;
import ru.nes.common.exception.ValidationException;
import ru.nes.modules.assignment.Assignment;
import ru.nes.modules.assignment.AssignmentRepository;
import ru.nes.modules.submission.dto.GradeRequest;
import ru.nes.modules.submission.dto.SubmissionRequest;
import ru.nes.modules.user.User;
import ru.nes.modules.user.UserRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubmissionServiceTest {

    @Mock SubmissionRepository submissionRepository;
    @Mock AssignmentRepository assignmentRepository;
    @Mock UserRepository userRepository;
    @InjectMocks SubmissionService submissionService;

    @Test
    void create_duplicate_throwsConflict() {
        Assignment a = Assignment.builder().id(1L).title("A").maxScore(50).build();
        User s = User.builder().id(2L).name("S").email("s@x.com").role(User.Role.STUDENT).build();
        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(a));
        when(userRepository.findById(2L)).thenReturn(Optional.of(s));
        when(submissionRepository.existsByAssignmentIdAndStudentId(1L, 2L)).thenReturn(true);

        assertThatThrownBy(() -> submissionService.create(new SubmissionRequest("x", 1L, 2L)))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already submitted");
    }

    @Test
    void grade_exceedsMaxScore_throwsValidation() {
        Assignment a = Assignment.builder().id(1L).title("A").maxScore(50).build();
        Submission sub = Submission.builder().id(10L).assignment(a).build();
        when(submissionRepository.findById(10L)).thenReturn(Optional.of(sub));

        assertThatThrownBy(() -> submissionService.grade(10L, new GradeRequest(999, "x")))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("exceeds max score");
    }

    @Test
    void grade_notFound_throwsNotFound() {
        when(submissionRepository.findById(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> submissionService.grade(999L, new GradeRequest(10, "x")))
                .isInstanceOf(NotFoundException.class);
    }
}