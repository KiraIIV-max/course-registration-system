package com.courseregistration.auth.controller;

import com.courseregistration.auth.dto.request.CreateAdminRequest;
import com.courseregistration.auth.dto.response.UserResponse;
import com.courseregistration.auth.service.AdminService;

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

import java.util.List;

@RestController
@RequestMapping("/api/auth/admins")
@Tag(
        name = "Admin Management",
        description = "Administrator account management"
)
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {

        this.adminService = adminService;
    }

    // Create Admin

    @Operation(summary = "Create a new administrator")
    @PostMapping
    public ResponseEntity<UserResponse> createAdmin(

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody CreateAdminRequest request) {

        Long currentAdminId =
                Long.valueOf(jwt.getSubject());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(adminService.createAdmin(
                        currentAdminId,
                        request
                ));
    }

    // Get All Admins

    @Operation(summary = "Get all administrators")
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllAdmins(

            @AuthenticationPrincipal Jwt jwt) {

        Long currentAdminId =
                Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                adminService.getAllAdmins(currentAdminId)
        );
    }

    // Get Admin By ID

    @Operation(summary = "Get administrator by ID")
    @GetMapping("/{adminId}")
    public ResponseEntity<UserResponse> getAdminById(

            @AuthenticationPrincipal Jwt jwt,

            @PathVariable Long adminId) {

        Long currentAdminId =
                Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                adminService.getAdminById(
                        currentAdminId,
                        adminId
                )
        );
    }

    // Delete Admin

    @Operation(summary = "Delete an administrator")
    @DeleteMapping("/{adminId}")
    public ResponseEntity<Void> deleteAdmin(

            @AuthenticationPrincipal Jwt jwt,

            @PathVariable Long adminId) {

        Long currentAdminId =
                Long.valueOf(jwt.getSubject());

        adminService.deleteAdmin(
                currentAdminId,
                adminId
        );

        return ResponseEntity.noContent().build();
    }
}
