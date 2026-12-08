package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(
        description = """
                Request used to enroll a student in a course.

                STUDENT:
                Student ID is optional and resolved
                through Auth Service.

                ADMIN:
                Student ID must be provided.
                """
)

public record EnrollRequest(

        @Schema(

                description = """
                        Student profile identifier.

                        Required for ADMIN.
                        Optional for STUDENT.

                        Students cannot provide another
                        student's identifier.
                        """,

                example = "5",

                minimum = "1",

                requiredMode = Schema.RequiredMode.NOT_REQUIRED
        )

        @Positive(
                message = "Student ID must be greater than zero"
        )

        Long studentId,

        @Schema(

                description = "Identifier of the course to enroll in",

                example = "10",

                minimum = "1",

                requiredMode = Schema.RequiredMode.REQUIRED
        )

        @NotNull(
                message = "Course ID is required"
        )

        @Positive(
                message = "Course ID must be greater than zero"
        )

        Long courseId

) {
}
