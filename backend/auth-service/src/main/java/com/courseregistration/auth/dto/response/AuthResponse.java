
package com.courseregistration.auth.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Successful authentication response")
public record AuthResponse(

    @Schema(
            description = "Signed JWT access token",
            example = "eyJhbGciOiJIUzI1NiJ9.example.signature"
    )
    String accessToken,

    @Schema(example = "Bearer")
    String tokenType,

    @Schema(
            description = "Token lifetime in seconds",
            example = "3600"
    )
    Long expiresIn,

    @Schema(description = "Authenticated user information")
    UserResponse user

) {}
