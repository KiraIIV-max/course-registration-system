
package com.example.demo.controller;

import com.example.demo.dto.EnrollmentResponse;
import com.example.demo.exception.ErrorResponse;
import com.example.demo.service.EnrollmentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
@Tag(
        name = "Enrollment Approval",
        description = "Administrator approval and rejection of enrollment requests"
)
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class EnrollmentApprovalController {

    private final EnrollmentService enrollmentService;

    public EnrollmentApprovalController(
            EnrollmentService enrollmentService) {

        this.enrollmentService = enrollmentService;
    }

    @Operation(
            summary = "List requests awaiting administrator approval",
            description = """
                    Returns enrollment requests awaiting approval.

                    Required role: ADMIN.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Enrollment requests retrieved successfully"),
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
    @GetMapping("/requests")
    public ResponseEntity<List<EnrollmentResponse>> getRequests(

            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        return ResponseEntity.ok(
                enrollmentService.getRequests(jwt)
        );
    }

    @Operation(
            summary = "Approve an enrollment request",
            description = """
                    Approves an enrollment request and reserves a course seat.

                    The student account must be enabled.
                    The registration period, schedule, credit limit
                    and course capacity rules must be satisfied.

                    Previously confirmed enrollments are returned
                    without reserving another seat.

                    Required role: ADMIN.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Enrollment approved or already confirmed"),
            @ApiResponse(responseCode = "400",
                    description = "Invalid enrollment ID",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401",
                    description = "Authentication required",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403",
                    description = "Access denied or student account disabled",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404",
                    description = "Enrollment or related resource not found",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409",
                    description = "Enrollment violates a business rule or capacity constraint",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "502",
                    description = "Invalid downstream service response",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503",
                    description = "Required service temporarily unavailable",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class)))
    })
    @PostMapping("/{enrollmentId}/approve")
    public ResponseEntity<EnrollmentResponse> approve(

            @Parameter(description = "Enrollment ID", example = "15")
            @PathVariable Long enrollmentId,

            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        return ResponseEntity.ok(
                enrollmentService.approve(enrollmentId, jwt)
        );
    }

    @Operation(
            summary = "Reject an enrollment request",
            description = """
                    Rejects an unprocessed enrollment request.

                    Only requests in the REQUESTED state can be rejected.

                    Required role: ADMIN.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Enrollment request rejected successfully"),
            @ApiResponse(responseCode = "400",
                    description = "Invalid enrollment ID",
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
                    description = "Enrollment not found",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409",
                    description = "Enrollment is not in a rejectable state",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503",
                    description = "Account validation unavailable",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class)))
    })
    @PostMapping("/{enrollmentId}/reject")
    public ResponseEntity<EnrollmentResponse> reject(

            @Parameter(description = "Enrollment ID", example = "15")
            @PathVariable Long enrollmentId,

            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        return ResponseEntity.ok(
                enrollmentService.reject(enrollmentId, jwt)
        );
    }
}
