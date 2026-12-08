package com.courseregistration.grade.client;

import com.courseregistration.grade.dto.EnrollmentResponse;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "enrollment-service")
public interface EnrollmentClient {

    @GetMapping("/api/enrollments/{enrollmentId}")
    EnrollmentResponse getEnrollmentById(

        @PathVariable("enrollmentId")
        Long enrollmentId,

        @RequestHeader("Authorization")
        String authorization

    );
}
