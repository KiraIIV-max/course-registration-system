package com.courseregistration.course.dto.request;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record CourseScheduleRequest(

        DayOfWeek dayOfWeek,

        LocalTime startTime,

        LocalTime endTime

) {
}
