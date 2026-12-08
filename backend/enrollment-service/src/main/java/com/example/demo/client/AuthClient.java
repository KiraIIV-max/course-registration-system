package com.example.demo.client;

import com.example.demo.dto.StudentProfileResponse;

import org.springframework.cloud.openfeign.FeignClient;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "auth-service")
public interface AuthClient {

    // ==========================================
    // GET AUTHENTICATED STUDENT PROFILE
    // ==========================================

    @GetMapping("/api/students/me")
    StudentProfileResponse getMyProfile(

            @RequestHeader("Authorization")
            String authorization
    );

    // ==========================================
    // GET STUDENT BY ID - ADMIN
    // ==========================================

    @GetMapping("/api/students/{studentId}")
    StudentProfileResponse getStudentById(

            @PathVariable("studentId")
            Long studentId,

            @RequestHeader("Authorization")
            String authorization
    );
}
