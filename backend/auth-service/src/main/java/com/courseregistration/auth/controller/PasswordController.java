package com.courseregistration.auth.controller;

import com.courseregistration.auth.dto.request.ChangePasswordRequest;
import com.courseregistration.auth.service.PasswordService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Password Management")
public class PasswordController {

    private final PasswordService passwordService;

    public PasswordController(
            PasswordService passwordService) {

        this.passwordService = passwordService;
    }

    @Operation(summary = "Change current user password")
    @PutMapping("/change-password")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ChangePasswordRequest request) {

        Long userId = Long.valueOf(jwt.getSubject());

        passwordService.changePassword(userId, request);

        return ResponseEntity.noContent().build();
    }
}
