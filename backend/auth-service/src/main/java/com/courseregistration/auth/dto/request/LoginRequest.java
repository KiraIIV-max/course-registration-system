package com.courseregistration.auth.dto.request;

import jakarta.validation.constraints.*;

public record LoginRequest(

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 150)
    String email,

    @NotBlank(message = "Password is required")
    String password

) {}
