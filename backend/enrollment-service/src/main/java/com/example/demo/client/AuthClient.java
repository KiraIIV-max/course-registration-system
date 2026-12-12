package com.example.demo.client;

import com.example.demo.dto.StudentProfileResponse;
import com.example.demo.dto.StudentAccountStatusResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "auth-service")
public interface AuthClient {
    @GetMapping("/api/students/me")
    StudentProfileResponse getMyProfile(@RequestHeader("Authorization") String authorization);

    @GetMapping("/api/students/{studentId}")
    StudentProfileResponse getStudentById(@PathVariable("studentId") Long studentId,
        @RequestHeader("Authorization") String authorization);

    @GetMapping("/api/students/{studentId}/status")
    StudentAccountStatusResponse getStudentStatus(@PathVariable("studentId") Long studentId,
        @RequestHeader("Authorization") String authorization);

    @GetMapping("/api/auth/admins/{adminId}")
    void verifyAdmin(@PathVariable("adminId") Long adminId,
        @RequestHeader("Authorization") String authorization);
}
