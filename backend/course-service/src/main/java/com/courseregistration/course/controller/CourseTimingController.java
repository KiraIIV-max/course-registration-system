package com.courseregistration.course.controller;

import com.courseregistration.course.dto.request.CourseScheduleRequest;
import com.courseregistration.course.dto.request.RegistrationPeriodRequest;
import com.courseregistration.course.dto.response.CourseTimingResponse;

import com.courseregistration.course.service.CourseTimingService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/courses")
@Tag(
        name = "Course Timing",
        description = "Course schedules and registration periods"
)
@SecurityRequirement(name = "bearerAuth")
public class CourseTimingController {

    private final CourseTimingService courseTimingService;

    public CourseTimingController(
            CourseTimingService courseTimingService) {

        this.courseTimingService = courseTimingService;
    }

    // Get Course Schedule

    @Operation(summary = "Get course schedule")
    @GetMapping("/{courseId}/schedule")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<CourseTimingResponse> getSchedule(

            @PathVariable Long courseId) {

        return ResponseEntity.ok(
                courseTimingService.getTiming(courseId)
        );
    }

    // Update Course Schedule

    @Operation(summary = "Update course schedule")
    @PutMapping("/{courseId}/schedule")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CourseTimingResponse> updateSchedule(

            @PathVariable Long courseId,

            @Valid @RequestBody
            CourseScheduleRequest request) {

        return ResponseEntity.ok(
                courseTimingService.updateSchedule(
                        courseId,
                        request
                )
        );
    }

    // Get Registration Period

    @Operation(summary = "Get course registration period")
    @GetMapping("/{courseId}/registration-period")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<CourseTimingResponse> getRegistrationPeriod(

            @PathVariable Long courseId) {

        return ResponseEntity.ok(
                courseTimingService.getTiming(courseId)
        );
    }

    // Update Registration Period

    @Operation(summary = "Update course registration period")
    @PutMapping("/{courseId}/registration-period")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CourseTimingResponse> updateRegistrationPeriod(

            @PathVariable Long courseId,

            @Valid @RequestBody
            RegistrationPeriodRequest request) {

        return ResponseEntity.ok(
                courseTimingService.updateRegistrationPeriod(
                        courseId,
                        request
                )
        );
    }
}
