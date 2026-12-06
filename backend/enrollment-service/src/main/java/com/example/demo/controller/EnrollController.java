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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.transaction.annotation.Transactional;

@RestController
public class EnrollController {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;

    public EnrollController(EnrollmentRepository enrollmentRepository, CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
    }

    @PostMapping("/enroll")
    @Transactional
    public ResponseEntity<Void> enrollStudent(@Valid @RequestBody EnrollRequest request) {

        if (enrollmentRepository.existsByStudentIdAndCourse_Id(request.studentId(), request.courseId())) {
            return ResponseEntity.status(409).build();
        }

        var course = courseRepository.findByIdForUpdate(request.courseId());
        if (course.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        var selectedCourse = course.get();
        if (!selectedCourse.isAvailable()) {
            return ResponseEntity.status(409).build();
        }

        enrollmentRepository.save(new Enrollment(request.studentId(), selectedCourse));
        selectedCourse.setSeatsTaken(selectedCourse.getSeatsTaken() + 1);
        courseRepository.save(selectedCourse);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/withdraw")
    @Transactional
    public ResponseEntity<Void> withdrawStudent(@Valid @RequestBody EnrollRequest request) {
        var enrollment = enrollmentRepository.findByStudentIdAndCourse_Id(
                request.studentId(), request.courseId());

        if (enrollment.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        var selectedCourse = enrollment.get().getCourse();
        enrollmentRepository.delete(enrollment.get());

        if (selectedCourse.getSeatsTaken() > 0) {
            selectedCourse.setSeatsTaken(selectedCourse.getSeatsTaken() - 1);
            courseRepository.save(selectedCourse);
        }

        return ResponseEntity.noContent().build();
    }

}
