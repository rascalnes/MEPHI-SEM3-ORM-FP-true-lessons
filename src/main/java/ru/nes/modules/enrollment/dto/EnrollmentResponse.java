package ru.nes.modules.enrollment.dto;

import ru.nes.modules.enrollment.Enrollment;

import java.time.OffsetDateTime;

public record EnrollmentResponse(
        Long id,
        Long studentId,
        Long courseId,
        OffsetDateTime enrolledAt,
        Enrollment.Status status
) {
    public static EnrollmentResponse from(Enrollment enrollment) {
        return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getStudent().getId(),
                enrollment.getCourse().getId(),
                enrollment.getEnrolledAt(),
                enrollment.getStatus()
        );
    }
}