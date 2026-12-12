package com.courseregistration.course.dto.response;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record CourseTimingResponse(

        Long courseId,

        String courseCode,

        String semester,

        Integer creditHours,

        DayOfWeek dayOfWeek,

        LocalTime startTime,

        LocalTime endTime,

        LocalDateTime registrationStart,

        LocalDateTime registrationEnd,

        boolean registrationOpen

) {
}
