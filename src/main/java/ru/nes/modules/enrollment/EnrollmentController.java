package ru.nes.modules.enrollment;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.nes.modules.enrollment.dto.EnrollmentRequest;
import ru.nes.modules.enrollment.dto.EnrollmentResponse;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentResponse create(@Valid @RequestBody EnrollmentRequest request) {
        return enrollmentService.create(request);
    }

    @GetMapping
    public List<EnrollmentResponse> list() {
        return enrollmentService.list();
    }

    @GetMapping("/{id}")
    public EnrollmentResponse getById(@PathVariable Long id) {
        return enrollmentService.getById(id);
    }

    @GetMapping("/by-course/{courseId}")
    public List<EnrollmentResponse> listByCourse(@PathVariable Long courseId) {
        return enrollmentService.listByCourse(courseId);
    }

    @GetMapping("/by-student/{studentId}")
    public List<EnrollmentResponse> listByStudent(@PathVariable Long studentId) {
        return enrollmentService.listByStudent(studentId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        enrollmentService.delete(id);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteByStudentAndCourse(@RequestParam Long studentId, @RequestParam Long courseId) {
        enrollmentService.deleteByStudentAndCourse(studentId, courseId);
    }
}