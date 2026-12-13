
package com.courseregistration.auth.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Student account activation status")
public record StudentAccountStatusResponse(

        @Schema(example = "9")
        Long studentId,

        @Schema(example = "13")
        Long userId,

        @Schema(example = "student@example.com")
        String email,

        @Schema(
                description = "Whether the student account is enabled",
                example = "true"
        )
        boolean enabled

) {
}
