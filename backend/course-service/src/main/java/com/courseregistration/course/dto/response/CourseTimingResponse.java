
package com.courseregistration.course.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Schema(description = "Course schedule and registration period information")
public record CourseTimingResponse(

        @Schema(example = "1")
        Long courseId,

        @Schema(example = "CS301")
        String courseCode,

        @Schema(example = "Spring 2027")
        String semester,

        @Schema(example = "3")
        Integer creditHours,

        @Schema(example = "MONDAY")
        DayOfWeek dayOfWeek,

        @Schema(
                type = "string",
                example = "09:00:00"
        )
        LocalTime startTime,

        @Schema(
                type = "string",
                example = "11:00:00"
        )
        LocalTime endTime,

        @Schema(
                type = "string",
                example = "2027-02-01T08:00:00"
        )
        LocalDateTime registrationStart,

        @Schema(
                type = "string",
                example = "2027-02-14T23:59:59"
        )
        LocalDateTime registrationEnd,

        @Schema(
                description = "Whether registration is currently open",
                example = "false"
        )
        boolean registrationOpen

) {
}
