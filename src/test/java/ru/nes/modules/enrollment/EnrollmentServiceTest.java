package ru.nes.modules.enrollment;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.nes.common.exception.ConflictException;
import ru.nes.common.exception.NotFoundException;
import ru.nes.common.exception.ValidationException;
import ru.nes.modules.course.Course;
import ru.nes.modules.course.CourseRepository;
import ru.nes.modules.enrollment.dto.EnrollmentRequest;
import ru.nes.modules.user.User;
import ru.nes.modules.user.UserRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock EnrollmentRepository enrollmentRepository;
    @Mock UserRepository userRepository;
    @Mock CourseRepository courseRepository;
    @InjectMocks EnrollmentService enrollmentService;

    @Test
    void create_nonStudent_throwsValidation() {
        User teacher = User.builder().id(3L).name("T").email("t@x.com").role(User.Role.TEACHER).build();
        when(userRepository.findById(3L)).thenReturn(Optional.of(teacher));

        assertThatThrownBy(() -> enrollmentService.create(new EnrollmentRequest(3L, 1L)))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("not a STUDENT");
    }

    @Test
    void create_studentNotFound_throwsNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> enrollmentService.create(new EnrollmentRequest(999L, 1L)))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void create_duplicate_throwsConflict() {
        User student = User.builder().id(2L).name("S").email("s@x.com").role(User.Role.STUDENT).build();
        Course course = Course.builder().id(1L).title("C").build();
        when(userRepository.findById(2L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(enrollmentRepository.existsByStudentIdAndCourseId(2L, 1L)).thenReturn(true);

        assertThatThrownBy(() -> enrollmentService.create(new EnrollmentRequest(2L, 1L)))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already enrolled");
    }
}