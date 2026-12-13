
package com.courseregistration.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Administrator account creation request")
public record CreateAdminRequest(

        @Schema(example = "admin@example.com")
        @NotBlank
        @Email
        @Size(max = 150)
        String email,

        @Schema(
                description = "Administrator password",
                example = "Admin@Secure123",
                format = "password"
        )
        @NotBlank
        @Size(min = 12, max = 72)
        String password

) {
}
