package com.courseregistration.auth.dto.response;

public record StudentProfileResponse(

    Long id,

    Long userId,

    String studentNumber,

    String fullName,

    String department,

    Integer academicLevel

) {}
