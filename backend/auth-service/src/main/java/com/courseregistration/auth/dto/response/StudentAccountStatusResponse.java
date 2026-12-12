package com.courseregistration.auth.dto.response;

public record StudentAccountStatusResponse(

        Long studentId,

        Long userId,

        String email,

        boolean enabled

) {
}
