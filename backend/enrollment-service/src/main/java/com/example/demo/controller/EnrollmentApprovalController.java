package com.example.demo.controller;

import com.example.demo.dto.EnrollmentResponse;
import com.example.demo.service.EnrollmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
@Tag(name = "Enrollment Approval")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class EnrollmentApprovalController {
    private final EnrollmentService enrollmentService;

    public EnrollmentApprovalController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @GetMapping("/requests")
    @Operation(summary = "List requests awaiting administrator approval")
    public ResponseEntity<List<EnrollmentResponse>> getRequests(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(enrollmentService.getRequests(jwt));
    }

    @PostMapping("/{enrollmentId}/approve")
    @Operation(summary = "Approve a request and reserve a course seat")
    public ResponseEntity<EnrollmentResponse> approve(@PathVariable Long enrollmentId, @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(enrollmentService.approve(enrollmentId, jwt));
    }

    @PostMapping("/{enrollmentId}/reject")
    @Operation(summary = "Reject an unprocessed enrollment request")
    public ResponseEntity<EnrollmentResponse> reject(@PathVariable Long enrollmentId, @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(enrollmentService.reject(enrollmentId, jwt));
    }
}
