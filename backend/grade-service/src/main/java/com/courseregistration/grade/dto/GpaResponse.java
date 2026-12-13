
package com.courseregistration.grade.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Calculated GPA and academic statistics")
public record GpaResponse(

        @Schema(
                description = "Student profile ID",
                example = "9"
        )
        Long studentId,

        @Schema(
                description = "Credit-hour weighted GPA",
                example = "3.50"
        )
        BigDecimal gpa,

        @Schema(
                description = "Maximum GPA scale",
                example = "4.00"
        )
        BigDecimal maxGpa,

        @Schema(
                description = "Total credit hours included in GPA calculation",
                example = "12"
        )
        Integer totalCreditHours,

        @Schema(
                description = "Number of graded courses",
                example = "4"
        )
        Integer gradedCourses,

        @Schema(
                description = "Number of passed courses",
                example = "4"
        )
        Integer passedCourses,

        @Schema(
                description = "Number of failed courses",
                example = "0"
        )
        Integer failedCourses

) {
}
