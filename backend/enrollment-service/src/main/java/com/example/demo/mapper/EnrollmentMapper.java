package com.example.demo.mapper;

import com.example.demo.dto.EnrollmentResponse;
import com.example.demo.entity.Enrollment;

public final class EnrollmentMapper {

    private EnrollmentMapper() {
    }

    public static EnrollmentResponse toResponse(
            Enrollment enrollment
    ) {

        return new EnrollmentResponse(

                enrollment.getId(),

                enrollment.getStudentId(),

                enrollment.getCourseId(),

                enrollment.getStatus(),

                enrollment.getEnrolledAt(),

                enrollment.getCreatedAt()
        );
    }
}
