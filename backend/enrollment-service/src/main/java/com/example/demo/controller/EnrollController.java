package com.example.demo.controller;

import com.example.demo.dto.EnrollRequest;
import com.example.demo.service.EnrollmentService;
import com.example.demo.service.EnrollmentService.EnrollmentResult;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EnrollController {

    private final EnrollmentService enrollmentService;

    public EnrollController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping("/enroll")
    public ResponseEntity<Void> enrollStudent(@Valid @RequestBody EnrollRequest request) {
        EnrollmentResult result = enrollmentService.enroll(
                request.studentId(), request.courseId());

        return switch (result) {
            case SUCCESS -> ResponseEntity.ok().build();
            case COURSE_NOT_FOUND -> ResponseEntity.notFound().build();
            case CONFLICT -> ResponseEntity.status(409).build();
            default -> ResponseEntity.badRequest().build();
        };
    }

    @DeleteMapping("/withdraw")
    public ResponseEntity<Void> withdrawStudent(@Valid @RequestBody EnrollRequest request) {
        EnrollmentResult result = enrollmentService.withdraw(
                request.studentId(), request.courseId());

        return switch (result) {
            case WITHDRAWN -> ResponseEntity.noContent().build();
            case NOT_FOUND -> ResponseEntity.notFound().build();
            default -> ResponseEntity.badRequest().build();
        };
    }
}
