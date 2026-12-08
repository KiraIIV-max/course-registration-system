package com.courseregistration.auth.dto.request;

import jakarta.validation.constraints.*;

public record UpdateStudentProfileRequest(

    @NotBlank(message = "Full name is required")
    @Size(max = 120)
    String fullName,

    @NotBlank(message = "Department is required")
    @Size(max = 100)
    String department,

    @NotNull(message = "Academic level is required")
    @Positive(message = "Academic level must be positive")
    Integer academicLevel

) {}
