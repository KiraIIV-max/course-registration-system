
package com.courseregistration.auth.dto.request;

import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Student profile update request")
public record UpdateStudentProfileRequest(

    @Schema(example = "Ahmed Mohamed Ali")
    @NotBlank(message = "Full name is required")
    @Size(max = 120)
    String fullName,

    @Schema(
            description = "Academic department. Students cannot change their own department.",
            example = "Computer Science"
    )
    @NotBlank(message = "Department is required")
    @Size(max = 100)
    String department,

    @Schema(
            description = "Academic level. Students cannot change their own academic level.",
            example = "3"
    )
    @NotNull(message = "Academic level is required")
    @Positive(message = "Academic level must be positive")
    Integer academicLevel

) {}
