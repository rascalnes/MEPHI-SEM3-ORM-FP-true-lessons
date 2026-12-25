package ru.nes.modules.coursereview;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.nes.modules.coursereview.dto.CourseReviewRequest;
import ru.nes.modules.coursereview.dto.CourseReviewResponse;

import java.util.List;

@RestController
@RequestMapping("/api/course-reviews")
@RequiredArgsConstructor
public class CourseReviewController {

    private final CourseReviewService courseReviewService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseReviewResponse create(@Valid @RequestBody CourseReviewRequest request) {
        return courseReviewService.create(request);
    }

    @GetMapping
    public List<CourseReviewResponse> list() {
        return courseReviewService.list();
    }

    @GetMapping("/{id}")
    public CourseReviewResponse getById(@PathVariable Long id) {
        return courseReviewService.getById(id);
    }

    @GetMapping("/by-course/{courseId}")
    public List<CourseReviewResponse> listByCourse(@PathVariable Long courseId) {
        return courseReviewService.listByCourse(courseId);
    }

    @GetMapping("/by-student/{studentId}")
    public List<CourseReviewResponse> listByStudent(@PathVariable Long studentId) {
        return courseReviewService.listByStudent(studentId);
    }

    @PutMapping("/{id}")
    public CourseReviewResponse update(@PathVariable Long id, @Valid @RequestBody CourseReviewRequest request) {
        return courseReviewService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        courseReviewService.delete(id);
    }
}