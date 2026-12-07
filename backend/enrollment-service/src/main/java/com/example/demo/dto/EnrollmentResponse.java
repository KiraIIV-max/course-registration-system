package com.example.demo.dto;

import com.example.demo.entity.EnrollmentStatus;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(
        description = """
                Represents a student course enrollment
                and its current processing status.
                """
)

public record EnrollmentResponse(

        @Schema(
                description = "Unique enrollment identifier",
                example = "15"
        )

        Long id,

        @Schema(
                description = "Student profile identifier from Auth Service",
                example = "5"
        )

        Long studentId,

        @Schema(
                description = "Course identifier from Course Service",
                example = "10"
        )

        Long courseId,

        @Schema(

                description = """
                        Current enrollment status.

                        PENDING:
                        Seat reservation has not been
                        confirmed locally.

                        ENROLLED:
                        Seat reserved and enrollment confirmed.

                        WITHDRAWING:
                        Withdrawal started but not completed.
                        """,

                example = "ENROLLED",

                allowableValues = {
                        "PENDING",
                        "ENROLLED",
                        "WITHDRAWING"
                }
        )

        EnrollmentStatus status,

        @Schema(

                description = """
                        Date and time when enrollment
                        was successfully confirmed.

                        May be null for pending enrollments.
                        """,

                example = "2026-12-06T22:30:00Z",

                type = "string",

                format = "date-time",

                nullable = true
        )

        Instant enrolledAt,

        @Schema(

                description = """
                        Date and time when the enrollment
                        record was initially created.
                        """,

                example = "2026-12-06T22:29:59Z",

                type = "string",

                format = "date-time"
        )

        Instant createdAt

) {
}
