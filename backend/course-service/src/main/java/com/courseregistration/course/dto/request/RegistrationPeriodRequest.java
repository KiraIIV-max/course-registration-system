package com.courseregistration.course.dto.request;

import java.time.LocalDateTime;

public record RegistrationPeriodRequest(

        LocalDateTime registrationStart,

        LocalDateTime registrationEnd

) {
}
