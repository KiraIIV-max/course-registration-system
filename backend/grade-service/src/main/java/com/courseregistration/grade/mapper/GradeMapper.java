package com.courseregistration.grade.mapper;

import com.courseregistration.grade.dto.GradeResponse;
import com.courseregistration.grade.entity.Grade;

public final class GradeMapper {

    private GradeMapper() {
    }

    public static GradeResponse toResponse(Grade grade) {

        return new GradeResponse(

            grade.getId(),

            grade.getEnrollmentId(),

            grade.getStudentId(),

            grade.getCourseId(),

            grade.getScore(),

            grade.getCreatedAt(),

            grade.getUpdatedAt()
        );
    }
}
