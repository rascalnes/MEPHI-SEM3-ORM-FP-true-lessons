package ru.nes;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import ru.nes.common.exception.ConflictException;
import ru.nes.common.exception.NotFoundException;
import ru.nes.common.exception.ValidationException;
import ru.nes.modules.assignment.AssignmentRepository;
import ru.nes.modules.assignment.AssignmentService;
import ru.nes.modules.assignment.dto.AssignmentRequest;
import ru.nes.modules.assignment.dto.AssignmentResponse;
import ru.nes.modules.course.CourseRepository;
import ru.nes.modules.course.CourseService;
import ru.nes.modules.course.dto.CourseRequest;
import ru.nes.modules.course.dto.CourseResponse;
import ru.nes.modules.course.dto.CourseStructureResponse;
import ru.nes.modules.enrollment.EnrollmentRepository;
import ru.nes.modules.enrollment.EnrollmentService;
import ru.nes.modules.enrollment.dto.EnrollmentRequest;
import ru.nes.modules.lesson.LessonRepository;
import ru.nes.modules.lesson.LessonService;
import ru.nes.modules.lesson.dto.LessonRequest;
import ru.nes.modules.lesson.dto.LessonResponse;
import ru.nes.modules.module.ModuleRepository;
import ru.nes.modules.module.ModuleService;
import ru.nes.modules.module.dto.ModuleRequest;
import ru.nes.modules.module.dto.ModuleResponse;
import ru.nes.modules.submission.SubmissionService;
import ru.nes.modules.submission.dto.GradeRequest;
import ru.nes.modules.submission.dto.SubmissionRequest;
import ru.nes.modules.submission.dto.SubmissionResponse;
import ru.nes.modules.user.User;
import ru.nes.modules.user.UserRepository;
import ru.nes.modules.user.UserService;
import ru.nes.modules.user.dto.UserRequest;
import ru.nes.modules.user.dto.UserResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class IntegrationCrudTest {

    @Autowired UserService userService;
    @Autowired UserRepository userRepository;
    @Autowired CourseService courseService;
    @Autowired CourseRepository courseRepository;
    @Autowired ModuleService moduleService;
    @Autowired ModuleRepository moduleRepository;
    @Autowired LessonService lessonService;
    @Autowired LessonRepository lessonRepository;
    @Autowired AssignmentService assignmentService;
    @Autowired AssignmentRepository assignmentRepository;
    @Autowired EnrollmentService enrollmentService;
    @Autowired EnrollmentRepository enrollmentRepository;
    @Autowired SubmissionService submissionService;

    private UserResponse createTeacher(String suffix) {
        return userService.create(new UserRequest(
                "Teacher " + suffix,
                "teacher" + suffix + "@x.com",
                User.Role.TEACHER));
    }

    private UserResponse createStudent(String suffix) {
        return userService.create(new UserRequest(
                "Student " + suffix,
                "student" + suffix + "@x.com",
                User.Role.STUDENT));
    }

    @Test
    void userCrud_createReadUpdateDelete() {
        UserResponse created = userService.create(new UserRequest(
                "Ivan", "ivan@x.com", User.Role.STUDENT));
        assertThat(created.id()).isNotNull();
        assertThat(created.email()).isEqualTo("ivan@x.com");

        UserResponse fetched = userService.getById(created.id());
        assertThat(fetched.name()).isEqualTo("Ivan");

        UserResponse updated = userService.update(created.id(),
                new UserRequest("Ivan Updated", "ivan@x.com", User.Role.TEACHER));
        assertThat(updated.name()).isEqualTo("Ivan Updated");
        assertThat(updated.role()).isEqualTo(User.Role.TEACHER);

        userService.delete(created.id());
        assertThat(userRepository.findById(created.id())).isEmpty();
    }

    @Test
    void userCreate_duplicateEmail_throwsConflict() {
        userService.create(new UserRequest("A", "dup@x.com", User.Role.STUDENT));
        assertThatThrownBy(() -> userService.create(
                new UserRequest("B", "dup@x.com", User.Role.STUDENT)))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void userGetById_notFound_throwsNotFound() {
        assertThatThrownBy(() -> userService.getById(999L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void courseCrud_withNestedContent_andStructure() {
        UserResponse teacher = createTeacher("A");

        CourseResponse course = courseService.create(new CourseRequest(
                "Hibernate", "ORM", 30, null, teacher.id(), null, null));
        assertThat(course.id()).isNotNull();

        ModuleResponse module = moduleService.create(new ModuleRequest(
                "M1", 1, "desc", course.id()));
        LessonResponse lesson = lessonService.create(new LessonRequest(
                "L1", "content", null, module.id()));
        AssignmentResponse assignment = assignmentService.create(new AssignmentRequest(
                "A1", "desc", null, 50, lesson.id()));

        CourseStructureResponse structure = courseService.getStructure(course.id());
        assertThat(structure.modules()).hasSize(1);
        assertThat(structure.modules().get(0).lessons()).hasSize(1);
        assertThat(structure.modules().get(0).lessons().get(0).title()).isEqualTo("L1");
    }

    @Test
    void courseDelete_cascadesModulesLessonsAssignments() {
        UserResponse teacher = createTeacher("B");
        CourseResponse course = courseService.create(new CourseRequest(
                "To Delete", null, null, null, teacher.id(), null, null));
        ModuleResponse module = moduleService.create(new ModuleRequest(
                "M1", 1, null, course.id()));
        LessonResponse lesson = lessonService.create(new LessonRequest(
                "L1", "content", null, module.id()));
        AssignmentResponse assignment = assignmentService.create(new AssignmentRequest(
                "A1", null, null, 50, lesson.id()));

        courseService.delete(course.id());

        assertThat(courseRepository.findById(course.id())).isEmpty();
        assertThat(moduleRepository.findById(module.id())).isEmpty();
        assertThat(lessonRepository.findById(lesson.id())).isEmpty();
        assertThat(assignmentRepository.findById(assignment.id())).isEmpty();
    }

    @Test
    void courseDelete_withEnrollment_throwsConflict() {
        UserResponse teacher = createTeacher("C");
        UserResponse student = createStudent("C");
        CourseResponse course = courseService.create(new CourseRequest(
                "With Enrollment", null, null, null, teacher.id(), null, null));
        enrollmentService.create(new EnrollmentRequest(student.id(), course.id()));

        assertThatThrownBy(() -> courseService.delete(course.id()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("enrollments");
    }

    @Test
    void enrollmentCreate_duplicate_throwsConflict() {
        UserResponse teacher = createTeacher("D");
        UserResponse student = createStudent("D");
        CourseResponse course = courseService.create(new CourseRequest(
                "Enrollment Dup", null, null, null, teacher.id(), null, null));

        enrollmentService.create(new EnrollmentRequest(student.id(), course.id()));
        assertThatThrownBy(() -> enrollmentService.create(
                new EnrollmentRequest(student.id(), course.id())))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already enrolled");
    }

    @Test
    void enrollmentCreate_nonStudent_throwsValidation() {
        UserResponse teacher = createTeacher("E");
        CourseResponse course = courseService.create(new CourseRequest(
                "Role Check", null, null, null, teacher.id(), null, null));

        assertThatThrownBy(() -> enrollmentService.create(
                new EnrollmentRequest(teacher.id(), course.id())))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("not a STUDENT");
    }

    @Test
    void submissionCreate_andGrade() {
        UserResponse teacher = createTeacher("F");
        UserResponse student = createStudent("F");
        CourseResponse course = courseService.create(new CourseRequest(
                "Submission Test", null, null, null, teacher.id(), null, null));
        ModuleResponse module = moduleService.create(new ModuleRequest("M1", 1, null, course.id()));
        LessonResponse lesson = lessonService.create(new LessonRequest("L1", null, null, module.id()));
        AssignmentResponse assignment = assignmentService.create(new AssignmentRequest(
                "A1", null, null, 50, lesson.id()));

        SubmissionResponse submission = submissionService.create(new SubmissionRequest(
                "my answer", assignment.id(), student.id()));
        assertThat(submission.id()).isNotNull();
        assertThat(submission.score()).isNull();

        SubmissionResponse graded = submissionService.grade(submission.id(),
                new GradeRequest(45, "good"));
        assertThat(graded.score()).isEqualTo(45);
        assertThat(graded.feedback()).isEqualTo("good");
    }

    @Test
    void submissionCreate_duplicate_throwsConflict() {
        UserResponse teacher = createTeacher("G");
        UserResponse student = createStudent("G");
        CourseResponse course = courseService.create(new CourseRequest(
                "Submission Dup", null, null, null, teacher.id(), null, null));
        ModuleResponse module = moduleService.create(new ModuleRequest("M1", 1, null, course.id()));
        LessonResponse lesson = lessonService.create(new LessonRequest("L1", null, null, module.id()));
        AssignmentResponse assignment = assignmentService.create(new AssignmentRequest(
                "A1", null, null, 50, lesson.id()));

        submissionService.create(new SubmissionRequest("first", assignment.id(), student.id()));
        assertThatThrownBy(() -> submissionService.create(
                new SubmissionRequest("second", assignment.id(), student.id())))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already submitted");
    }

    @Test
    void submissionGrade_exceedsMaxScore_throwsValidation() {
        UserResponse teacher = createTeacher("H");
        UserResponse student = createStudent("H");
        CourseResponse course = courseService.create(new CourseRequest(
                "Grade Check", null, null, null, teacher.id(), null, null));
        ModuleResponse module = moduleService.create(new ModuleRequest("M1", 1, null, course.id()));
        LessonResponse lesson = lessonService.create(new LessonRequest("L1", null, null, module.id()));
        AssignmentResponse assignment = assignmentService.create(new AssignmentRequest(
                "A1", null, null, 50, lesson.id()));
        SubmissionResponse submission = submissionService.create(new SubmissionRequest(
                "answer", assignment.id(), student.id()));

        assertThatThrownBy(() -> submissionService.grade(submission.id(),
                new GradeRequest(999, "too much")))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("exceeds max score");
    }
}