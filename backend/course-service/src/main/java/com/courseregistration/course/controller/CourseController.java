package com.courseregistration.course.controller;

import com.courseregistration.course.dto.request.CreateCourseRequest;
import com.courseregistration.course.dto.request.UpdateCourseRequest;
import com.courseregistration.course.dto.response.CourseResponse;
import com.courseregistration.course.dto.response.CourseAvailabilityResponse;

import com.courseregistration.course.service.CourseService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    // ==========================================
    // CREATE COURSE
    // ==========================================

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CourseResponse> createCourse(
            @Valid @RequestBody CreateCourseRequest request) {

        CourseResponse response =
                courseService.createCourse(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // ==========================================
    // GET ALL COURSES / SEARCH / FILTER
    // ==========================================

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<List<CourseResponse>> getAllCourses(

            @RequestParam(name = "keyword", required = false)
            String keyword,

            @RequestParam(name = "semester", required = false)
            String semester,

            @RequestParam(name = "available", required = false)
            Boolean available,

            @RequestParam(name = "creditHours", required = false)
            Integer creditHours,

            @RequestParam(name = "instructorName", required = false)
            String instructorName) {

        List<CourseResponse> courses =
                courseService.searchCourses(
                        keyword,
                        semester,
                        available,
                        creditHours,
                        instructorName
                );

        return ResponseEntity.ok(courses);
    }

    // ==========================================
    // GET COURSE BY ID
    // ==========================================

    @GetMapping("/{courseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<CourseResponse> getCourseById(
            @PathVariable("courseId") Long courseId) {

        return ResponseEntity.ok(
                courseService.getCourseById(courseId)
        );
    }

    // ==========================================
    // UPDATE COURSE
    // ==========================================

    @PutMapping("/{courseId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CourseResponse> updateCourse(
            @PathVariable("courseId") Long courseId,
            @Valid @RequestBody UpdateCourseRequest request) {

        return ResponseEntity.ok(
                courseService.updateCourse(courseId, request)
        );
    }

    // ==========================================
    // DELETE COURSE
    // ==========================================

    @DeleteMapping("/{courseId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCourse(
            @PathVariable("courseId") Long courseId) {

        courseService.deleteCourse(courseId);

        return ResponseEntity.noContent().build();
    }

    // ==========================================
    // GET COURSE AVAILABILITY
    // ==========================================

    @GetMapping("/{courseId}/availability")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<CourseAvailabilityResponse>
            getCourseAvailability(
                    @PathVariable("courseId") Long courseId) {

        return ResponseEntity.ok(
                courseService.getCourseAvailability(courseId)
        );
    }
}