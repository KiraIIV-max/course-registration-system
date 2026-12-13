
package com.courseregistration.course.dto.request;

import jakarta.validation.constraints.*;

import io.swagger.v3.oas.annotations.media.Schema;

public record CreateCourseRequest(

        @Schema(
                description = "Unique course code",
                example = "CS301"
        )
        @NotBlank
        @Size(max = 20)
        String courseCode,

        @Schema(example = "Software Engineering II")
        @NotBlank
        @Size(max = 150)
        String title,

        @Schema(example = "Software architecture and development")
        String description,

        @Schema(example = "3")
        @NotNull
        @Positive
        Integer creditHours,

        @Schema(example = "40")
        @NotNull
        @Positive
        Integer capacity,

        @Schema(example = "Dr. Ahmed Ali")
        @Size(max = 120)
        String instructorName,

        @Schema(example = "Fall 2026")
        @Size(max = 30)
        String semester

) {
}
