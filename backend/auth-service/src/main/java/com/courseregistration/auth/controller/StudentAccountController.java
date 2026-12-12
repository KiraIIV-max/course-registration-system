package com.courseregistration.auth.controller;

import com.courseregistration.auth.dto.request.RegisterRequest;
import com.courseregistration.auth.dto.request.UpdateStudentStatusRequest;

import com.courseregistration.auth.dto.response.StudentProfileResponse;
import com.courseregistration.auth.dto.response.StudentAccountStatusResponse;

import com.courseregistration.auth.service.AuthService;
import com.courseregistration.auth.service.StudentAccountService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
@Tag(
        name = "Student Account Management",
        description = "Create, enable and disable student accounts"
)
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class StudentAccountController {

    private final AuthService authService;
    private final StudentAccountService studentAccountService;

    public StudentAccountController(
            AuthService authService,
            StudentAccountService studentAccountService) {

        this.authService = authService;
        this.studentAccountService = studentAccountService;
    }

    // Create Student

    @Operation(summary = "Create a student account as administrator")
    @PostMapping
    public ResponseEntity<StudentProfileResponse> createStudent(

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody RegisterRequest request) {

        Long adminId =
                Long.valueOf(jwt.getSubject());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(authService.createStudentByAdmin(
                        adminId,
                        request
                ));
    }

    // Get Account Status

    @Operation(summary = "Get student account status")
    @GetMapping("/{studentId}/status")
    public ResponseEntity<StudentAccountStatusResponse> getStatus(

            @AuthenticationPrincipal Jwt jwt,

            @PathVariable Long studentId) {

        Long adminId =
                Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                studentAccountService.getStatus(
                        adminId,
                        studentId
                )
        );
    }

    // Update Account Status

    @Operation(summary = "Enable or disable a student account")
    @PatchMapping("/{studentId}/status")
    public ResponseEntity<StudentAccountStatusResponse> updateStatus(

            @AuthenticationPrincipal Jwt jwt,

            @PathVariable Long studentId,

            @Valid @RequestBody UpdateStudentStatusRequest request) {

        Long adminId =
                Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                studentAccountService.updateStatus(
                        adminId,
                        studentId,
                        request
                )
        );
    }
}
