package com.courseregistration.grade.dto;

import java.time.Instant;

public record EnrollmentResponse(

    Long id,

    Long studentId,

    Long courseId,

    String status,

    Instant enrolledAt,

    Instant createdAt

) {
}
