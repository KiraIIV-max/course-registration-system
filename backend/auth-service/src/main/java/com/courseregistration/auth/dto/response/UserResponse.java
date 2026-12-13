
package com.courseregistration.auth.dto.response;

import com.courseregistration.auth.entity.Role;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "User account information")
public record UserResponse(

    @Schema(example = "13")
    Long id,

    @Schema(example = "student@example.com")
    String email,

    @Schema(example = "STUDENT")
    Role role,

    @Schema(example = "2026-12-13T10:00:00Z")
    Instant createdAt

) {}
