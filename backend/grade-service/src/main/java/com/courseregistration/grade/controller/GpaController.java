
package com.courseregistration.grade.controller;

import com.courseregistration.grade.dto.GpaResponse;
import com.courseregistration.grade.service.GpaService;
import com.courseregistration.grade.exception.ErrorResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/grades")
@Tag(
        name = "GPA",
        description = "Student GPA calculation and academic statistics"
)
@SecurityRequirement(name = "bearerAuth")
public class GpaController {

    private final GpaService gpaService;

    public GpaController(GpaService gpaService) {

        this.gpaService = gpaService;
    }

    @Operation(
            summary = "Get current student's GPA",
            description = """
                    Calculates the authenticated student's cumulative GPA
                    using recorded grades and course credit hours.

                    The GPA is calculated on a 4.00 scale.
                    Returns academic statistics including graded,
                    passed and failed courses.

                    Required role: STUDENT.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Student GPA calculated successfully"),
            @ApiResponse(responseCode = "400",
                    description = "Invalid request",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401",
                    description = "Authentication required",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403",
                    description = "Student access required",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404",
                    description = "Student or related resource not found",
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
    @GetMapping("/me/gpa")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<GpaResponse> getMyGpa(

            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        return ResponseEntity.ok(
                gpaService.getMyGpa(jwt)
        );
    }

    @Operation(
            summary = "Get GPA by student ID",
            description = """
                    Calculates the specified student's cumulative GPA
                    using recorded grades and course credit hours.

                    The GPA is calculated on a 4.00 scale.
                    Allows administrators to review student
                    academic performance.

                    Required role: ADMIN.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Student GPA calculated successfully"),
            @ApiResponse(responseCode = "400",
                    description = "Invalid student ID",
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
                    description = "Student or related resource not found",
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
    @GetMapping("/student/{studentId}/gpa")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GpaResponse> getStudentGpa(

            @Parameter(description = "Student profile ID", example = "9")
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
