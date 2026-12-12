package com.example.demo.dto;

import com.example.demo.entity.EnrollmentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Student course enrollment and its current status")
public record EnrollmentResponse(
    @Schema(description = "Enrollment identifier", example = "15") Long id,
    @Schema(description = "Student profile ID", example = "5") Long studentId,
    @Schema(description = "Course identifier", example = "10") Long courseId,
    @Schema(description = "REQUESTED: awaiting approval; PENDING: seat processing; ENROLLED: confirmed; REJECTED: refused; WITHDRAWING: withdrawal processing", example = "REQUESTED", allowableValues = {"REQUESTED", "PENDING", "ENROLLED", "REJECTED", "WITHDRAWING"}) EnrollmentStatus status,
    @Schema(description = "Confirmation timestamp; null before confirmation", nullable = true) Instant enrolledAt,
    @Schema(description = "Creation timestamp") Instant createdAt
) {}
