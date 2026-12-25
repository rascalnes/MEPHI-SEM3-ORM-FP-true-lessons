package ru.nes.modules.enrollment;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nes.common.exception.ConflictException;
import ru.nes.common.exception.NotFoundException;
import ru.nes.common.exception.ValidationException;
import ru.nes.modules.course.Course;
import ru.nes.modules.course.CourseRepository;
import ru.nes.modules.enrollment.dto.EnrollmentRequest;
import ru.nes.modules.enrollment.dto.EnrollmentResponse;
import ru.nes.modules.user.User;
import ru.nes.modules.user.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    @Transactional
    public EnrollmentResponse create(EnrollmentRequest request) {
        User student = userRepository.findById(request.studentId())
                .orElseThrow(() -> new NotFoundException("Student not found: " + request.studentId()));
        if (student.getRole() != User.Role.STUDENT) {
            throw new ValidationException("User with id " + request.studentId() + " is not a STUDENT");
        }
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new NotFoundException("Course not found: " + request.courseId()));
        if (enrollmentRepository.existsByStudentIdAndCourseId(request.studentId(), request.courseId())) {
            throw new ConflictException("Student " + request.studentId()
                    + " is already enrolled in course " + request.courseId());
        }
        Enrollment enrollment = Enrollment.builder()
                .student(student)
                .course(course)
                .status(Enrollment.Status.ACTIVE)
                .build();
        return EnrollmentResponse.from(enrollmentRepository.save(enrollment));
    }

    public List<EnrollmentResponse> list() {
        return enrollmentRepository.findAll().stream().map(EnrollmentResponse::from).toList();
    }

    public EnrollmentResponse getById(Long id) {
        return EnrollmentResponse.from(findEnrollment(id));
    }

    public List<EnrollmentResponse> listByCourse(Long courseId) {
        return enrollmentRepository.findByCourseId(courseId)
                .stream().map(EnrollmentResponse::from).toList();
    }

    public List<EnrollmentResponse> listByStudent(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId)
                .stream().map(EnrollmentResponse::from).toList();
    }

    @Transactional
    public EnrollmentResponse updateStatus(Long id, Enrollment.Status status) {
        Enrollment enrollment = findEnrollment(id);
        enrollment.setStatus(status);
        return EnrollmentResponse.from(enrollment);
    }

    @Transactional
    public void delete(Long id) {
        if (!enrollmentRepository.existsById(id)) {
            throw new NotFoundException("Enrollment not found: " + id);
        }
        enrollmentRepository.deleteById(id);
    }

    private Enrollment findEnrollment(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Enrollment not found: " + id));
    }

    @Transactional
    public void deleteByStudentAndCourse(Long studentId, Long courseId) {
        Enrollment enrollment = enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId)
                .orElseThrow(() -> new NotFoundException(
                        "Enrollment not found for student " + studentId + " and course " + courseId));
        enrollmentRepository.delete(enrollment);
    }
}