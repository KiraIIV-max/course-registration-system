
package com.courseregistration.auth.controller;

import com.courseregistration.auth.dto.request.CreateAdminRequest;
import com.courseregistration.auth.dto.response.UserResponse;
import com.courseregistration.auth.service.AdminService;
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

    @Operation(
            summary = "Create a new administrator",
            description = """
                    Creates a new administrator account with the ADMIN role.

                    The email must be unique.
                    The password must contain at least 12 characters
                    and must not exceed 72 UTF-8 bytes.

                    Required role: ADMIN.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201",
                    description = "Administrator created successfully"),
            @ApiResponse(responseCode = "400",
                    description = "Invalid administrator data",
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
                    description = "Email already exists",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503",
                    description = "Account validation unavailable",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<UserResponse> createAdmin(

            @Parameter(hidden = true)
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

    @Operation(
            summary = "Get all administrators",
            description = """
                    Returns all administrator accounts ordered by ID.

                    Required role: ADMIN.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Administrators retrieved successfully"),
            @ApiResponse(responseCode = "401",
                    description = "Authentication required",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403",
                    description = "Administrator access required",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503",
                    description = "Account validation unavailable",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class)))
    })
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllAdmins(

            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        Long currentAdminId =
                Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                adminService.getAllAdmins(currentAdminId)
        );
    }

    @Operation(
            summary = "Get administrator by ID",
            description = """
                    Retrieves an administrator account using its user ID.

                    Required role: ADMIN.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Administrator retrieved successfully"),
            @ApiResponse(responseCode = "400",
                    description = "Invalid administrator ID format",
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
                    description = "Administrator not found",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503",
                    description = "Account validation unavailable",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class)))
    })
    @GetMapping("/{adminId}")
    public ResponseEntity<UserResponse> getAdminById(

            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt,

            @Parameter(description = "Administrator user ID", example = "2")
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

    @Operation(
            summary = "Delete an administrator",
            description = """
                    Deletes an existing administrator account.

                    Administrators cannot delete their own accounts.
                    Student accounts cannot be deleted through this endpoint.

                    Required role: ADMIN.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204",
                    description = "Administrator deleted successfully",
                    content = @Content),
            @ApiResponse(responseCode = "400",
                    description = "Invalid ID format or attempted self-deletion",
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
                    description = "Administrator not found",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409",
                    description = "Deletion violates a database constraint",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503",
                    description = "Account validation unavailable",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{adminId}")
    public ResponseEntity<Void> deleteAdmin(

            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt,

            @Parameter(description = "Administrator user ID", example = "2")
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
