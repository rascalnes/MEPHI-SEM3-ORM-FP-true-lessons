package ru.nes.modules.coursereview;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nes.common.exception.NotFoundException;
import ru.nes.common.exception.ValidationException;
import ru.nes.modules.course.Course;
import ru.nes.modules.course.CourseRepository;
import ru.nes.modules.coursereview.dto.CourseReviewRequest;
import ru.nes.modules.coursereview.dto.CourseReviewResponse;
import ru.nes.modules.user.User;
import ru.nes.modules.user.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseReviewService {

    private final CourseReviewRepository courseReviewRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    @Transactional
    public CourseReviewResponse create(CourseReviewRequest request) {
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new NotFoundException("Course not found: " + request.courseId()));
        User student = userRepository.findById(request.studentId())
                .orElseThrow(() -> new NotFoundException("Student not found: " + request.studentId()));
        if (student.getRole() != User.Role.STUDENT) {
            throw new ValidationException("User with id " + request.studentId() + " is not a STUDENT");
        }
        CourseReview review = CourseReview.builder()
                .rating(request.rating())
                .comment(request.comment())
                .course(course)
                .student(student)
                .build();
        return CourseReviewResponse.from(courseReviewRepository.save(review));
    }

    public List<CourseReviewResponse> list() {
        return courseReviewRepository.findAll().stream().map(CourseReviewResponse::from).toList();
    }

    public CourseReviewResponse getById(Long id) {
        return CourseReviewResponse.from(findReview(id));
    }

    public List<CourseReviewResponse> listByCourse(Long courseId) {
        return courseReviewRepository.findByCourseId(courseId)
                .stream().map(CourseReviewResponse::from).toList();
    }

    public List<CourseReviewResponse> listByStudent(Long studentId) {
        return courseReviewRepository.findByStudentId(studentId)
                .stream().map(CourseReviewResponse::from).toList();
    }

    @Transactional
    public CourseReviewResponse update(Long id, CourseReviewRequest request) {
        CourseReview review = findReview(id);
        review.setRating(request.rating());
        review.setComment(request.comment());
        return CourseReviewResponse.from(review);
    }

    @Transactional
    public void delete(Long id) {
        if (!courseReviewRepository.existsById(id)) {
            throw new NotFoundException("CourseReview not found: " + id);
        }
        courseReviewRepository.deleteById(id);
    }

    private CourseReview findReview(Long id) {
        return courseReviewRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("CourseReview not found: " + id));
    }
}