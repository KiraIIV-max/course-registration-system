package com.example.demo.controller;

import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.EnrollRequest;
import com.example.demo.repository.EnrollmentRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
public class EnrollController {

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @PostMapping("/enroll")
    public ResponseEntity<Void> enrollStudent(@RequestBody EnrollRequest request) {
        if (enrollmentRepository.existsByStudentIdAndCourse_Id(request.studentId(), request.courseId())) {
            return ResponseEntity.status(409).build(); // Conflict
        }
        return ResponseEntity.ok().build();
    }
}
