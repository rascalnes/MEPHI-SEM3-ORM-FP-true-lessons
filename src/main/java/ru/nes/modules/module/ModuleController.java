package ru.nes.modules.module;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.nes.modules.module.dto.ModuleRequest;
import ru.nes.modules.module.dto.ModuleResponse;

import java.util.List;

@RestController
@RequestMapping("/api/modules")
@RequiredArgsConstructor
public class ModuleController {

    private final ModuleService moduleService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ModuleResponse create(@Valid @RequestBody ModuleRequest request) {
        return moduleService.create(request);
    }

    @GetMapping
    public List<ModuleResponse> list() {
        return moduleService.list();
    }

    @GetMapping("/{id}")
    public ModuleResponse getById(@PathVariable Long id) {
        return moduleService.getById(id);
    }

    @GetMapping("/by-course/{courseId}")
    public List<ModuleResponse> listByCourse(@PathVariable Long courseId) {
        return moduleService.listByCourse(courseId);
    }

    @PutMapping("/{id}")
    public ModuleResponse update(@PathVariable Long id, @Valid @RequestBody ModuleRequest request) {
        return moduleService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        moduleService.delete(id);
    }
}