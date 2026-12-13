
package com.courseregistration.auth.dto.request;

import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "User authentication request")
public record LoginRequest(

    @Schema(example = "student@example.com")
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 150)
    String email,

    @Schema(example = "Student@123", format = "password")
    @NotBlank(message = "Password is required")
    String password

) {}
