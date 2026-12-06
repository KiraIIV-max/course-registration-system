package com.example.demo.controller;

import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.EnrollRequest;
import com.example.demo.entity.Enrollment;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.EnrollmentRepository;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
public class EnrollController {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;

    public EnrollController(EnrollmentRepository enrollmentRepository, CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
    }

    @PostMapping("/enroll")
    public ResponseEntity<Void> enrollStudent(@Valid @RequestBody EnrollRequest request) {

        if (enrollmentRepository.existsByStudentIdAndCourse_Id(request.studentId(), request.courseId())) {
            return ResponseEntity.status(409).build();
        }

        var course = courseRepository.findById(request.courseId());
        if (course.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        enrollmentRepository.save(new Enrollment(request.studentId(), course.get()));
        return ResponseEntity.ok().build();
    }

}
