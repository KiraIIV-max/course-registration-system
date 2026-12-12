package com.courseregistration.grade.client;

import com.courseregistration.grade.dto.StudentProfileResponse;

import org.springframework.cloud.openfeign.FeignClient;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "auth-service")
public interface AuthClient {

    @GetMapping("/api/students/me")
    StudentProfileResponse getMyProfile(

            @RequestHeader("Authorization")
            String authorization
    );

    @GetMapping("/api/students/{studentId}")
    StudentProfileResponse getStudentById(

            @PathVariable("studentId")
            Long studentId,

            @RequestHeader("Authorization")
            String authorization
    );
}
