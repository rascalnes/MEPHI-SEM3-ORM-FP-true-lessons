package ru.nes.modules.submission;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.nes.modules.submission.dto.GradeRequest;
import ru.nes.modules.submission.dto.SubmissionRequest;
import ru.nes.modules.submission.dto.SubmissionResponse;

import java.util.List;

@RestController
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubmissionResponse create(@Valid @RequestBody SubmissionRequest request) {
        return submissionService.create(request);
    }

    @GetMapping
    public List<SubmissionResponse> list() {
        return submissionService.list();
    }

    @GetMapping("/{id}")
    public SubmissionResponse getById(@PathVariable Long id) {
        return submissionService.getById(id);
    }

    @GetMapping("/by-assignment/{assignmentId}")
    public List<SubmissionResponse> listByAssignment(@PathVariable Long assignmentId) {
        return submissionService.listByAssignment(assignmentId);
    }

    @GetMapping("/by-student/{studentId}")
    public List<SubmissionResponse> listByStudent(@PathVariable Long studentId) {
        return submissionService.listByStudent(studentId);
    }

    @PutMapping("/{id}/grade")
    public SubmissionResponse grade(@PathVariable Long id, @Valid @RequestBody GradeRequest request) {
        return submissionService.grade(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        submissionService.delete(id);
    }
}