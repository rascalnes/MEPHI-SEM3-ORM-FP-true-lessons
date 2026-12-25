package ru.nes.modules.profile.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProfileRequest(
        @NotNull Long userId,
        String bio,
        @Size(max = 500) String avatarUrl
) {
}