
package com.courseregistration.auth.dto.request;

import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Student account registration request")
public record RegisterRequest(

    @Schema(example = "student@example.com")
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 150)
    String email,

    @Schema(example = "Student@123", format = "password")
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must contain at least 8 characters")
    String password,

    @Schema(example = "20260001")
    @NotBlank(message = "Student number is required")
    @Size(max = 30)
    String studentNumber,

    @Schema(example = "Ahmed Ali")
    @NotBlank(message = "Full name is required")
    @Size(max = 120)
    String fullName,

    @Schema(example = "Computer Science")
    @NotBlank(message = "Department is required")
    @Size(max = 100)
    String department,

    @Schema(example = "3")
    @NotNull(message = "Academic level is required")
    @Positive(message = "Academic level must be positive")
    Integer academicLevel

) {}
