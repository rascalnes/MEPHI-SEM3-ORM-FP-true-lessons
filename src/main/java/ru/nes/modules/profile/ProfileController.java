package ru.nes.modules.profile;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.nes.modules.profile.dto.ProfileRequest;
import ru.nes.modules.profile.dto.ProfileResponse;

import java.util.List;

@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProfileResponse create(@Valid @RequestBody ProfileRequest request) {
        return profileService.create(request);
    }

    @GetMapping
    public List<ProfileResponse> list() {
        return profileService.list();
    }

    @GetMapping("/{id}")
    public ProfileResponse getById(@PathVariable Long id) {
        return profileService.getById(id);
    }

    @GetMapping("/by-user/{userId}")
    public ProfileResponse getByUserId(@PathVariable Long userId) {
        return profileService.getByUserId(userId);
    }

    @PutMapping("/{id}")
    public ProfileResponse update(@PathVariable Long id, @Valid @RequestBody ProfileRequest request) {
        return profileService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        profileService.delete(id);
    }
}