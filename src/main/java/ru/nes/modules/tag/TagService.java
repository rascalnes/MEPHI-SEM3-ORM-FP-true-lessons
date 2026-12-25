package ru.nes.modules.tag;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nes.common.exception.ConflictException;
import ru.nes.common.exception.NotFoundException;
import ru.nes.modules.tag.dto.TagRequest;
import ru.nes.modules.tag.dto.TagResponse;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TagService {

    private final TagRepository tagRepository;

    @Transactional
    public TagResponse create(TagRequest request) {
        if (tagRepository.existsByName(request.name())) {
            throw new ConflictException("Tag already exists: " + request.name());
        }
        Tag tag = Tag.builder().name(request.name()).build();
        return TagResponse.from(tagRepository.save(tag));
    }

    public List<TagResponse> list() {
        return tagRepository.findAll().stream().map(TagResponse::from).toList();
    }

    public TagResponse getById(Long id) {
        return TagResponse.from(findTag(id));
    }

    @Transactional
    public TagResponse update(Long id, TagRequest request) {
        Tag tag = findTag(id);
        if (!tag.getName().equals(request.name()) && tagRepository.existsByName(request.name())) {
            throw new ConflictException("Tag already exists: " + request.name());
        }
        tag.setName(request.name());
        return TagResponse.from(tag);
    }

    @Transactional
    public void delete(Long id) {
        if (!tagRepository.existsById(id)) {
            throw new NotFoundException("Tag not found: " + id);
        }
        tagRepository.deleteById(id);
    }

    private Tag findTag(Long id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Tag not found: " + id));
    }
}