package com.courseregistration.course.dto.request;

import jakarta.validation.constraints.*;

public record UpdateCourseRequest(

        @NotBlank
        @Size(max = 20)
        String courseCode,

        @NotBlank
        @Size(max = 150)
        String title,

        String description,

        @NotNull
        @Positive
        Integer creditHours,

        @NotNull
        @Positive
        Integer capacity,

        @Size(max = 120)
        String instructorName,

        @Size(max = 30)
        String semester

) {
}