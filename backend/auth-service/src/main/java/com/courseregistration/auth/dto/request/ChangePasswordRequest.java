
package com.courseregistration.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Authenticated user password change request")
public record ChangePasswordRequest(

        @Schema(
                description = "Current account password",
                example = "Student@123",
                format = "password"
        )
        @NotBlank
        String oldPassword,

        @Schema(
                description = "New password, different from the current password",
                example = "NewStudent@456",
                format = "password"
        )
        @NotBlank
        @Size(min = 8, max = 72)
        String newPassword

) {
}
