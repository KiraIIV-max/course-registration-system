
package com.courseregistration.grade.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Student academic grade information")
public record GradeResponse(

    @Schema(description = "Unique grade ID", example = "7")
    Long id,

    @Schema(description = "Confirmed enrollment ID", example = "15")
    Long enrollmentId,

    @Schema(description = "Student profile ID", example = "9")
    Long studentId,

    @Schema(description = "Course ID", example = "1")
    Long courseId,

    @Schema(
            description = "Academic score from 0 to 100",
            example = "85.50"
    )
    BigDecimal score,

    @Schema(example = "2026-12-13T10:00:00Z")
    Instant createdAt,

    @Schema(example = "2026-12-13T11:00:00Z")
    Instant updatedAt

) {
}
