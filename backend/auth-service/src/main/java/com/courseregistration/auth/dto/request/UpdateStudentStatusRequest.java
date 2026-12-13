
package com.courseregistration.auth.dto.request;

import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Enable or disable a student account")
public record UpdateStudentStatusRequest(

        @Schema(
                description = "True to enable the account, false to disable it",
                example = "false"
        )
        @NotNull(message = "Enabled status is required")
        Boolean enabled

) {
}
