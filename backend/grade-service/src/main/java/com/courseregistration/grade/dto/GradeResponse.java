package com.courseregistration.grade.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record GradeResponse(

    Long id,

    Long enrollmentId,

    Long studentId,

    Long courseId,

    BigDecimal score,

    Instant createdAt,

    Instant updatedAt

) {
}
