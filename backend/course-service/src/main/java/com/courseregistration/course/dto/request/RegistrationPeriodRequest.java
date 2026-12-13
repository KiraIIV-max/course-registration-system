
package com.courseregistration.course.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

public record RegistrationPeriodRequest(

        @Schema(
                description = "Course registration opening date and time",
                type = "string",
                example = "2027-02-01T08:00:00"
        )
        LocalDateTime registrationStart,

        @Schema(
                description = "Course registration closing date and time",
                type = "string",
                example = "2027-02-14T23:59:59"
        )
        LocalDateTime registrationEnd

) {
}
