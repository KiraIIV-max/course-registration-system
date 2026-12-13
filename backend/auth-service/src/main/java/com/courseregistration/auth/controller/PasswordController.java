
package com.courseregistration.auth.controller;

import com.courseregistration.auth.dto.request.ChangePasswordRequest;
import com.courseregistration.auth.service.PasswordService;
import com.courseregistration.auth.exception.ErrorResponse;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

@RestController
@RequestMapping("/api/auth")
@Tag(
        name = "Password Management",
        description = "Authenticated user password management"
)
@SecurityRequirement(name = "bearerAuth")
public class PasswordController {

    private final PasswordService passwordService;

    public PasswordController(
            PasswordService passwordService) {

        this.passwordService = passwordService;
    }

    @Operation(
            summary = "Change current user password",
            description = """
                    Changes the password of the authenticated user.

                    The current password must be correct.
                    The new password must contain at least 8 characters,
                    must not exceed 72 UTF-8 bytes,
                    and must differ from the current password.

                    Required roles: ADMIN or STUDENT.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Password changed successfully",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid new password or request data",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Invalid credentials or missing authentication",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Access denied or account disabled",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "503",
                    description = "Account validation unavailable",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            )
    })
    @PutMapping("/change-password")
    public ResponseEntity<Void> changePassword(

            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody ChangePasswordRequest request) {

        Long userId = Long.valueOf(jwt.getSubject());

        passwordService.changePassword(userId, request);

        return ResponseEntity.noContent().build();
    }
}
