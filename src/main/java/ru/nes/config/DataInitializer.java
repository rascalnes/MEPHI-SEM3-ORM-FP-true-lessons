package ru.nes.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.nes.modules.answeroption.AnswerOption;
import ru.nes.modules.answeroption.AnswerOptionRepository;
import ru.nes.modules.assignment.Assignment;
import ru.nes.modules.assignment.AssignmentRepository;
import ru.nes.modules.category.Category;
import ru.nes.modules.category.CategoryRepository;
import ru.nes.modules.course.Course;
import ru.nes.modules.course.CourseRepository;
import ru.nes.modules.enrollment.Enrollment;
import ru.nes.modules.enrollment.EnrollmentRepository;
import ru.nes.modules.lesson.Lesson;
import ru.nes.modules.lesson.LessonRepository;
import ru.nes.modules.module.Module;
import ru.nes.modules.module.ModuleRepository;
import ru.nes.modules.profile.ProfileRepository;
import ru.nes.modules.question.Question;
import ru.nes.modules.question.QuestionRepository;
import ru.nes.modules.quiz.Quiz;
import ru.nes.modules.quiz.QuizRepository;
import ru.nes.modules.submission.Submission;
import ru.nes.modules.submission.SubmissionRepository;
import ru.nes.modules.tag.Tag;
import ru.nes.modules.tag.TagRepository;
import ru.nes.modules.user.User;
import ru.nes.modules.user.UserRepository;

import java.time.LocalDate;
import java.util.Set;

@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final CourseRepository courseRepository;
    private final ModuleRepository moduleRepository;
    private final LessonRepository lessonRepository;
    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Demo data already present, skipping initialization");
            return;
        }

        User teacher = userRepository.save(User.builder()
                .name("Андрей Преподаватель")
                .email("teacher@truelessons.local")
                .role(User.Role.TEACHER)
                .build());
        User student = userRepository.save(User.builder()
                .name("Иван Студент")
                .email("student@truelessons.local")
                .role(User.Role.STUDENT)
                .build());

        profileRepository.save(ru.nes.modules.profile.Profile.builder()
                .user(student)
                .bio("Студент курса по ORM и Hibernate")
                .build());

        Category programming = categoryRepository.save(Category.builder()
                .name("Программирование").build());
        Category databases = categoryRepository.save(Category.builder()
                .name("Базы данных").build());

        Tag java = tagRepository.save(Tag.builder().name("Java").build());
        Tag hibernate = tagRepository.save(Tag.builder().name("Hibernate").build());
        Tag spring = tagRepository.save(Tag.builder().name("Spring").build());

        Course course = courseRepository.save(Course.builder()
                .title("Основы Hibernate")
                .description("Учебный курс по ORM и Hibernate: связи, lazy loading, JPQL")
                .duration(30)
                .startDate(LocalDate.now())
                .teacher(teacher)
                .category(programming)
                .tags(Set.of(java, hibernate, spring))
                .build());

        Course secondCourse = courseRepository.save(Course.builder()
                .title("PostgreSQL для разработчиков")
                .description("Практикум по PostgreSQL: индексы, транзакции, планы")
                .duration(20)
                .startDate(LocalDate.now().plusDays(14))
                .teacher(teacher)
                .category(databases)
                .tags(Set.of(spring))
                .build());

        Module module1 = moduleRepository.save(Module.builder()
                .course(course).title("Модуль 1. Введение в JPA")
                .description("Сущности, EntityManager, persistence context")
                .orderIndex(1).build());
        Module module2 = moduleRepository.save(Module.builder()
                .course(course).title("Модуль 2. Связи и Lazy Loading")
                .description("@OneToMany, @ManyToOne, @ManyToMany, LAZY vs EAGER")
                .orderIndex(2).build());

        Lesson lesson1 = lessonRepository.save(Lesson.builder()
                .module(module1).title("Урок 1.1. Что такое ORM")
                .content("Текст урока про ORM").build());
        Lesson lesson2 = lessonRepository.save(Lesson.builder()
                .module(module1).title("Урок 1.2. Первая сущность")
                .content("Текст урока про @Entity").build());
        Lesson lesson3 = lessonRepository.save(Lesson.builder()
                .module(module2).title("Урок 2.1. Lazy Loading на практике")
                .content("Текст урока про LAZY").build());

        Assignment assignment1 = assignmentRepository.save(Assignment.builder()
                .lesson(lesson1).title("Домашнее задание 1.1")
                .description("Настройте EntityManager и первую сущность")
                .maxScore(100).build());
        assignmentRepository.save(Assignment.builder()
                .lesson(lesson2).title("Домашнее задание 1.2")
                .description("Опишите связи @OneToMany и @ManyToOne")
                .maxScore(100).build());

        Quiz quiz = quizRepository.save(Quiz.builder()
                .module(module2).title("Тест по модулю 2")
                .timeLimitMinutes(15).build());

        Question q1 = questionRepository.save(Question.builder()
                .quiz(quiz).text("Какая связь по умолчанию является LAZY?")
                .type(Question.Type.SINGLE_CHOICE).build());
        answerOptionRepository.save(AnswerOption.builder()
                .question(q1).text("@OneToMany").isCorrect(true).build());
        answerOptionRepository.save(AnswerOption.builder()
                .question(q1).text("@ManyToOne").isCorrect(false).build());
        answerOptionRepository.save(AnswerOption.builder()
                .question(q1).text("@OneToOne").isCorrect(false).build());

        enrollmentRepository.save(Enrollment.builder()
                .student(student).course(course).status(Enrollment.Status.ACTIVE).build());

        submissionRepository.save(Submission.builder()
                .assignment(assignment1).student(student)
                .content("Моё решение ДЗ 1.1").build());

        log.info("Demo data initialized: users={}, courses={}, modules={}, lessons={}",
                userRepository.count(), courseRepository.count(),
                moduleRepository.count(), lessonRepository.count());
    }
}