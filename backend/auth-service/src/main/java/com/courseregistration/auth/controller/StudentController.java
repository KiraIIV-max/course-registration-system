package com.courseregistration.auth.controller;

import com.courseregistration.auth.dto.request.UpdateStudentProfileRequest;
import com.courseregistration.auth.dto.response.StudentProfileResponse;
import com.courseregistration.auth.service.StudentService;
import com.courseregistration.auth.exception.ErrorResponse;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@Tag(
        name = "Students",
        description = "Student profile management and administration"
)
@SecurityRequirement(name = "bearerAuth")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // =========================
    // Get All Students - ADMIN
    // =========================

    @Operation(
            summary = "Get all students",
            description = "Returns all student profiles. ADMIN role required."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Students retrieved successfully"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication required",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Administrator access required",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<StudentProfileResponse>> getAllStudents() {

        return ResponseEntity.ok(
                studentService.getAllStudents()
        );
    }

    // =========================
    // Get Student By ID - ADMIN
    // =========================

    @Operation(
            summary = "Get student by ID",
            description = """
                    Returns a student profile using its unique profile ID.
                    ADMIN role required.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Student retrieved successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid student ID",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication required",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Administrator access required",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Student not found",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @GetMapping("/{studentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StudentProfileResponse> getStudentById(

            @Parameter(
                    description = "Unique student profile ID",
                    example = "1",
                    required = true
            )
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                studentService.getStudentById(studentId)
        );
    }

    // =========================
    // Get My Profile - STUDENT
    // =========================

    @Operation(
            summary = "Get current student profile",
            description = """
                    Returns the authenticated student's profile.
                    The user ID is extracted from the verified JWT.
                    STUDENT role required.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Profile retrieved successfully"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Invalid or missing JWT token",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Student access required",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Student profile not found",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentProfileResponse> getMyProfile(

            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                studentService.getMyProfile(userId)
        );
    }

    // =========================
    // Update My Profile - STUDENT
    // =========================

    @Operation(
            summary = "Update own student profile",
            description = """
                    Allows a student to update their full name.
                    Department and academic level must remain unchanged.
                    Student number and user ID cannot be modified.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Profile updated successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid profile data",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication required",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Unauthorized profile modification",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Student profile not found",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @PutMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentProfileResponse> updateMyProfile(

            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody UpdateStudentProfileRequest request) {

        Long userId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                studentService.updateMyProfile(userId, request)
        );
    }

    // =========================
    // Update Student - ADMIN
    // =========================

    @Operation(
            summary = "Update a student profile",
            description = """
                    Allows administrators to update a student's full name,
                    department and academic level.
                    Student number and user ID cannot be modified.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Student profile updated successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid student data or ID",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication required",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Administrator access required",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Student not found",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @PutMapping("/{studentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StudentProfileResponse> updateStudentProfile(

            @Parameter(
                    description = "Unique student profile ID",
                    example = "1",
                    required = true
            )
            @PathVariable Long studentId,

            @Valid @RequestBody UpdateStudentProfileRequest request) {

        return ResponseEntity.ok(
                studentService.updateStudentProfile(studentId, request)
        );
    }
}
