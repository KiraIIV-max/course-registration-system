package com.courseregistration.grade.controller;

import com.courseregistration.grade.dto.GpaResponse;
import com.courseregistration.grade.service.GpaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/grades")
@Tag(
        name = "GPA",
        description = "Student GPA calculation"
)
@SecurityRequirement(name = "bearerAuth")
public class GpaController {

    private final GpaService gpaService;

    public GpaController(GpaService gpaService) {

        this.gpaService = gpaService;
    }

    // Get My GPA

    @Operation(summary = "Get current student's GPA")
    @GetMapping("/me/gpa")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<GpaResponse> getMyGpa(

            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        return ResponseEntity.ok(
                gpaService.getMyGpa(jwt)
        );
    }

    // Get Student GPA - ADMIN

    @Operation(summary = "Get GPA by student ID")
    @GetMapping("/student/{studentId}/gpa")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GpaResponse> getStudentGpa(

            @PathVariable Long studentId,

            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        return ResponseEntity.ok(
                gpaService.getStudentGpa(
                        studentId,
                        jwt
                )
        );
    }
}
