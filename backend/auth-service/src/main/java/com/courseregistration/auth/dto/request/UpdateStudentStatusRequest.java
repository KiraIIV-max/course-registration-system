package com.courseregistration.auth.dto.request;

import jakarta.validation.constraints.NotNull;

public record UpdateStudentStatusRequest(

        @NotNull(message = "Enabled status is required")
        Boolean enabled

) {
}
