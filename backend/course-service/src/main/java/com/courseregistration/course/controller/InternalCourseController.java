package com.courseregistration.course.controller;

import com.courseregistration.course.dto.response.CourseAvailabilityResponse;
import com.courseregistration.course.service.CourseReservationService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/internal/courses")
@PreAuthorize("hasRole('INTERNAL_SERVICE')")
public class InternalCourseController {

    private final CourseReservationService
            reservationService;

    public InternalCourseController(
            CourseReservationService reservationService
    ) {

        this.reservationService = reservationService;
    }

    // ==========================================
    // RESERVE COURSE SEAT
    // ==========================================

    @PostMapping("/{courseId}/reserve/{reservationId}")
    public ResponseEntity<CourseAvailabilityResponse> reserveSeat(

            @PathVariable("courseId") Long courseId,

            @PathVariable("reservationId") UUID reservationId
    ) {

        CourseAvailabilityResponse response =
                reservationService.reserveSeat(
                        courseId,
                        reservationId
                );

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // RELEASE COURSE SEAT
    // ==========================================

    @PostMapping("/{courseId}/release/{reservationId}")
    public ResponseEntity<CourseAvailabilityResponse> releaseSeat(

            @PathVariable("courseId") Long courseId,

            @PathVariable("reservationId") UUID reservationId
    ) {

        CourseAvailabilityResponse response =
                reservationService.releaseSeat(
                        courseId,
                        reservationId
                );

        return ResponseEntity.ok(response);
    }
}
