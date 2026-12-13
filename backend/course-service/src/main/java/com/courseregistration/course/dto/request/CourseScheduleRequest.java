
package com.courseregistration.course.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record CourseScheduleRequest(

        @Schema(
                description = "Day of the weekly lecture",
                example = "MONDAY"
        )
        DayOfWeek dayOfWeek,

        @Schema(
                description = "Lecture start time",
                type = "string",
                example = "09:00:00"
        )
        LocalTime startTime,

        @Schema(
                description = "Lecture end time",
                type = "string",
                example = "11:00:00"
        )
        LocalTime endTime

) {
}
