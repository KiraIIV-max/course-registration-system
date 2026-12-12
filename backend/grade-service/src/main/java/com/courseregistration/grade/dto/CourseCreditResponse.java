package com.courseregistration.grade.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CourseCreditResponse(

        Long id,

        Integer creditHours

) {
}
