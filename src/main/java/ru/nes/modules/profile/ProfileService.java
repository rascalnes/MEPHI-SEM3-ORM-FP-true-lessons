package ru.nes.modules.profile;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nes.common.exception.ConflictException;
import ru.nes.common.exception.NotFoundException;
import ru.nes.modules.profile.dto.ProfileRequest;
import ru.nes.modules.profile.dto.ProfileResponse;
import ru.nes.modules.user.User;
import ru.nes.modules.user.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;

    @Transactional
    public ProfileResponse create(ProfileRequest request) {
        if (profileRepository.existsByUserId(request.userId())) {
            throw new ConflictException("Profile already exists for user: " + request.userId());
        }
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new NotFoundException("User not found: " + request.userId()));
        Profile profile = Profile.builder()
                .user(user)
                .bio(request.bio())
                .avatarUrl(request.avatarUrl())
                .build();
        return ProfileResponse.from(profileRepository.save(profile));
    }

    public List<ProfileResponse> list() {
        return profileRepository.findAll().stream().map(ProfileResponse::from).toList();
    }

    public ProfileResponse getById(Long id) {
        return ProfileResponse.from(findProfile(id));
    }

    public ProfileResponse getByUserId(Long userId) {
        Profile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Profile not found for user: " + userId));
        return ProfileResponse.from(profile);
    }

    @Transactional
    public ProfileResponse update(Long id, ProfileRequest request) {
        Profile profile = findProfile(id);
        profile.setBio(request.bio());
        profile.setAvatarUrl(request.avatarUrl());
        return ProfileResponse.from(profile);
    }

    @Transactional
    public void delete(Long id) {
        if (!profileRepository.existsById(id)) {
            throw new NotFoundException("Profile not found: " + id);
        }
        profileRepository.deleteById(id);
    }

    private Profile findProfile(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Profile not found: " + id));
    }
}