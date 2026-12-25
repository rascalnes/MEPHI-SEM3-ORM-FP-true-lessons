package ru.nes.modules.user.dto;

import ru.nes.modules.user.User;

import java.time.OffsetDateTime;

public record UserResponse(
        Long id,
        String name,
        String email,
        User.Role role,
        OffsetDateTime createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}