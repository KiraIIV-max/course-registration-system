
package com.courseregistration.auth.controller;

import com.courseregistration.auth.dto.request.RegisterRequest;
import com.courseregistration.auth.dto.request.UpdateStudentStatusRequest;

import com.courseregistration.auth.dto.response.StudentProfileResponse;
import com.courseregistration.auth.dto.response.StudentAccountStatusResponse;

import com.courseregistration.auth.service.AuthService;
import com.courseregistration.auth.service.StudentAccountService;
import com.courseregistration.auth.exception.ErrorResponse;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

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

    @Operation(
            summary = "Create a student account as administrator",
            description = """
                    Creates a new student account and its associated profile.

                    The email and student number must be unique.
                    The created account receives the STUDENT role.

                    Required role: ADMIN.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201",
                    description = "Student account created successfully"),
            @ApiResponse(responseCode = "400",
                    description = "Invalid student registration data",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401",
                    description = "Authentication required",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403",
                    description = "Administrator access required",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409",
                    description = "Email or student number already exists",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503",
                    description = "Account validation unavailable",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<StudentProfileResponse> createStudent(

            @Parameter(hidden = true)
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

    @Operation(
            summary = "Get student account status",
            description = """
                    Retrieves whether the specified student account
                    is currently enabled or disabled.

                    Required role: ADMIN.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Student account status retrieved successfully"),
            @ApiResponse(responseCode = "400",
                    description = "Invalid student ID format",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401",
                    description = "Authentication required",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403",
                    description = "Administrator access required",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404",
                    description = "Student not found",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503",
                    description = "Account validation unavailable",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class)))
    })
    @GetMapping("/{studentId}/status")
    public ResponseEntity<StudentAccountStatusResponse> getStatus(

            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt,

            @Parameter(description = "Student profile ID", example = "9")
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

    @Operation(
            summary = "Enable or disable a student account",
            description = """
                    Updates the enabled status of a student account.

                    Disabled students cannot authenticate.
                    Existing access tokens are rejected on protected
                    requests through the API Gateway while the
                    account remains disabled.

                    Required role: ADMIN.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Student account status updated successfully"),
            @ApiResponse(responseCode = "400",
                    description = "Invalid account status or student ID format",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401",
                    description = "Authentication required",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403",
                    description = "Administrator access required",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404",
                    description = "Student not found",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503",
                    description = "Account validation unavailable",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class)))
    })
    @PatchMapping("/{studentId}/status")
    public ResponseEntity<StudentAccountStatusResponse> updateStatus(

            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt,

            @Parameter(description = "Student profile ID", example = "9")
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
