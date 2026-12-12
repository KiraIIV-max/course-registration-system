package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

@JsonIgnoreProperties(ignoreUnknown = true)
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
    Boolean registrationOpen
) {}
