package com.courseregistration.auth.dto.request;

import jakarta.validation.constraints.*;

public record RegisterRequest(

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 150)
    String email,

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must contain at least 8 characters")
    String password,

    @NotBlank(message = "Student number is required")
    @Size(max = 30)
    String studentNumber,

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
