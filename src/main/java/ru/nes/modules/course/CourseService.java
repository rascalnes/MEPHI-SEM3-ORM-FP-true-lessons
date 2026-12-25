package ru.nes.modules.course;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nes.common.exception.ConflictException;
import ru.nes.common.exception.NotFoundException;
import ru.nes.modules.category.Category;
import ru.nes.modules.category.CategoryRepository;
import ru.nes.modules.course.dto.CourseRequest;
import ru.nes.modules.course.dto.CourseResponse;
import ru.nes.modules.course.dto.CourseStructureResponse;
import ru.nes.modules.enrollment.EnrollmentRepository;
import ru.nes.modules.tag.Tag;
import ru.nes.modules.tag.TagRepository;
import ru.nes.modules.user.User;
import ru.nes.modules.user.UserRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Transactional
    public CourseResponse create(CourseRequest request) {
        User teacher = userRepository.findById(request.teacherId())
                .orElseThrow(() -> new NotFoundException("Teacher not found: " + request.teacherId()));
        if (teacher.getRole() != User.Role.TEACHER) {
            throw new ConflictException("User with id " + request.teacherId() + " is not a TEACHER");
        }
        Category category = null;
        if (request.categoryId() != null) {
            category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(() -> new NotFoundException("Category not found: " + request.categoryId()));
        }
        Set<Tag> tags = resolveTags(request.tagIds());

        Course course = Course.builder()
                .title(request.title())
                .description(request.description())
                .duration(request.duration())
                .startDate(request.startDate())
                .teacher(teacher)
                .category(category)
                .tags(tags)
                .build();
        return CourseResponse.from(courseRepository.save(course));
    }

    public List<CourseResponse> list() {
        return courseRepository.findAll().stream().map(CourseResponse::from).toList();
    }

    public CourseResponse getById(Long id) {
        return CourseResponse.from(findCourse(id));
    }

    @Transactional(readOnly = true)
    public CourseStructureResponse getStructure(Long id) {
        Course course = courseRepository.findWithModulesById(id)
                .orElseThrow(() -> new NotFoundException("Course not found: " + id));
        course.getModules().forEach(m -> m.getLessons().size());
        return CourseStructureResponse.from(course);
    }

    @Transactional
    public CourseResponse update(Long id, CourseRequest request) {
        Course course = findCourse(id);
        User teacher = userRepository.findById(request.teacherId())
                .orElseThrow(() -> new NotFoundException("Teacher not found: " + request.teacherId()));
        if (teacher.getRole() != User.Role.TEACHER) {
            throw new ConflictException("User with id " + request.teacherId() + " is not a TEACHER");
        }
        Category category = null;
        if (request.categoryId() != null) {
            category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(() -> new NotFoundException("Category not found: " + request.categoryId()));
        }
        course.setTitle(request.title());
        course.setDescription(request.description());
        course.setDuration(request.duration());
        course.setStartDate(request.startDate());
        course.setTeacher(teacher);
        course.setCategory(category);
        course.setTags(resolveTags(request.tagIds()));
        return CourseResponse.from(course);
    }

    @Transactional
    public void delete(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new NotFoundException("Course not found: " + id);
        }
        if (enrollmentRepository.countByCourseId(id) > 0) {
            throw new ConflictException("Cannot delete course " + id + ": there are enrollments");
        }
        courseRepository.deleteById(id);
    }

    private Course findCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Course not found: " + id));
    }

    private Set<Tag> resolveTags(Set<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return new HashSet<>();
        }
        Set<Tag> tags = new HashSet<>(tagRepository.findAllById(tagIds));
        if (tags.size() != tagIds.size()) {
            throw new NotFoundException("Some tags not found: " + tagIds);
        }
        return tags;
    }
}