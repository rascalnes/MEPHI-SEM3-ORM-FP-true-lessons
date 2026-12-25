package ru.nes.modules.module;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nes.common.exception.NotFoundException;
import ru.nes.modules.course.Course;
import ru.nes.modules.course.CourseRepository;
import ru.nes.modules.module.dto.ModuleRequest;
import ru.nes.modules.module.dto.ModuleResponse;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ModuleService {

    private final ModuleRepository moduleRepository;
    private final CourseRepository courseRepository;

    @Transactional
    public ModuleResponse create(ModuleRequest request) {
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new NotFoundException("Course not found: " + request.courseId()));
        Module module = Module.builder()
                .title(request.title())
                .orderIndex(request.orderIndex())
                .description(request.description())
                .course(course)
                .build();
        return ModuleResponse.from(moduleRepository.save(module));
    }

    public List<ModuleResponse> list() {
        return moduleRepository.findAll().stream().map(ModuleResponse::from).toList();
    }

    public ModuleResponse getById(Long id) {
        return ModuleResponse.from(findModule(id));
    }

    public List<ModuleResponse> listByCourse(Long courseId) {
        return moduleRepository.findByCourseIdOrderByOrderIndexAsc(courseId)
                .stream().map(ModuleResponse::from).toList();
    }

    @Transactional
    public ModuleResponse update(Long id, ModuleRequest request) {
        Module module = findModule(id);
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new NotFoundException("Course not found: " + request.courseId()));
        module.setTitle(request.title());
        module.setOrderIndex(request.orderIndex());
        module.setDescription(request.description());
        module.setCourse(course);
        return ModuleResponse.from(module);
    }

    @Transactional
    public void delete(Long id) {
        if (!moduleRepository.existsById(id)) {
            throw new NotFoundException("Module not found: " + id);
        }
        moduleRepository.deleteById(id);
    }

    private Module findModule(Long id) {
        return moduleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Module not found: " + id));
    }
}