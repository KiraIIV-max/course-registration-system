package com.courseregistration.grade.dto;

public record StudentProfileResponse(

    Long id,

    Long userId,

    String studentNumber,

    String fullName,

    String department,

    Integer academicLevel

) {
}
