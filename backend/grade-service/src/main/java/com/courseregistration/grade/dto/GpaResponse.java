package com.courseregistration.grade.dto;

import java.math.BigDecimal;

public record GpaResponse(

        Long studentId,

        BigDecimal gpa,

        BigDecimal maxGpa,

        Integer totalCreditHours,

        Integer gradedCourses,

        Integer passedCourses,

        Integer failedCourses

) {
}
