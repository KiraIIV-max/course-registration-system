package com.courseregistration.auth.mapper;

import com.courseregistration.auth.entity.StudentProfile;
import com.courseregistration.auth.dto.response.StudentProfileResponse;

public final class StudentProfileMapper {

    private StudentProfileMapper() {
    }

    public static StudentProfileResponse toResponse(
            StudentProfile profile) {

        return new StudentProfileResponse(
                profile.getId(),
                profile.getUser().getId(),
                profile.getStudentNumber(),
                profile.getFullName(),
                profile.getDepartment(),
                profile.getAcademicLevel()
        );
    }
}
