package com.courseregistration.grade.controller;

import com.courseregistration.grade.dto.CreateGradeRequest;
import com.courseregistration.grade.dto.UpdateGradeRequest;
import com.courseregistration.grade.dto.GradeResponse;

import com.courseregistration.grade.service.GradeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/grades")
@Tag(
    name = "Grades",
    description = "Student academic grade management"
)
@SecurityRequirement(name = "bearerAuth")
public class GradeController {

    private final GradeService gradeService;

    public GradeController(GradeService gradeService) {

        this.gradeService = gradeService;
    }

    // ========================================
    // CREATE GRADE
    // ========================================

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Create a grade",
        description = """
            Creates one grade for a confirmed enrollment.
            The score must be between 0 and 100.
            Only administrators may create grades.
            """
    )
    @ApiResponses({

        @ApiResponse(
            responseCode = "201",
            description = "Grade created successfully"
        ),

        @ApiResponse(
            responseCode = "400",
            description = "Invalid request"
        ),

        @ApiResponse(
            responseCode = "401",
            description = "Authentication required"
        ),

        @ApiResponse(
            responseCode = "403",
            description = "Administrator access required"
        ),

        @ApiResponse(
            responseCode = "404",
            description = "Enrollment not found"
        ),

        @ApiResponse(
            responseCode = "409",
            description = "Duplicate grade or invalid enrollment state"
        ),

        @ApiResponse(
            responseCode = "502",
            description = "Invalid downstream response"
        ),

        @ApiResponse(
            responseCode = "503",
            description = "Enrollment Service unavailable"
        )
    })
    public ResponseEntity<GradeResponse> createGrade(

            @Valid
            @RequestBody
            CreateGradeRequest request,

            @Parameter(hidden = true)
            @AuthenticationPrincipal
            Jwt jwt

    ) {

        return ResponseEntity

                .status(HttpStatus.CREATED)

                .body(
                    gradeService.createGrade(request, jwt)
                );
    }

    // ========================================
    // UPDATE GRADE
    // ========================================

    @PutMapping("/{gradeId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Update a grade",
        description = "Updates the numeric grade score."
    )
    @ApiResponses({

        @ApiResponse(
            responseCode = "200",
            description = "Grade updated successfully"
        ),

        @ApiResponse(
            responseCode = "400",
            description = "Invalid request"
        ),

        @ApiResponse(
            responseCode = "401",
            description = "Authentication required"
        ),

        @ApiResponse(
            responseCode = "403",
            description = "Access denied"
        ),

        @ApiResponse(
            responseCode = "404",
            description = "Grade not found"
        ),

        @ApiResponse(
            responseCode = "409",
            description = "Concurrent update conflict"
        )
    })
    public ResponseEntity<GradeResponse> updateGrade(

            @PathVariable
            Long gradeId,

            @Valid
            @RequestBody
            UpdateGradeRequest request,

            @Parameter(hidden = true)
            @AuthenticationPrincipal
            Jwt jwt

    ) {

        return ResponseEntity.ok(

            gradeService.updateGrade(
                gradeId,
                request,
                jwt
            )
        );
    }

    // ========================================
    // DELETE GRADE
    // ========================================

    @DeleteMapping("/{gradeId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Delete a grade",
        description = "Deletes a grade by its identifier."
    )
    @ApiResponses({

        @ApiResponse(
            responseCode = "204",
            description = "Grade deleted successfully"
        ),

        @ApiResponse(
            responseCode = "400",
            description = "Invalid grade identifier"
        ),

        @ApiResponse(
            responseCode = "401",
            description = "Authentication required"
        ),

        @ApiResponse(
            responseCode = "403",
            description = "Access denied"
        ),

        @ApiResponse(
            responseCode = "404",
            description = "Grade not found"
        ),

        @ApiResponse(
            responseCode = "409",
            description = "Concurrent modification conflict"
        )
    })
    public ResponseEntity<Void> deleteGrade(

            @PathVariable
            Long gradeId,

            @Parameter(hidden = true)
            @AuthenticationPrincipal
            Jwt jwt

    ) {

        gradeService.deleteGrade(gradeId, jwt);

        return ResponseEntity.noContent().build();
    }

    // ========================================
    // GET ALL GRADES
    // ========================================

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all grades")
    @ApiResponses({

        @ApiResponse(
            responseCode = "200",
            description = "Grades retrieved successfully"
        ),

        @ApiResponse(
            responseCode = "401",
            description = "Authentication required"
        ),

        @ApiResponse(
            responseCode = "403",
            description = "Administrator access required"
        )
    })
    public ResponseEntity<List<GradeResponse>> getAllGrades(

            @Parameter(hidden = true)
            @AuthenticationPrincipal
            Jwt jwt

    ) {

        return ResponseEntity.ok(
            gradeService.getAllGrades(jwt)
        );
    }

    // ========================================
    // GET GRADE BY ID
    // ========================================

    @GetMapping("/{gradeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    @Operation(
        summary = "Get grade by ID",
        description = """
            Administrators can retrieve any grade.
            Students can retrieve only their own grades.
            """
    )
    @ApiResponses({

        @ApiResponse(
            responseCode = "200",
            description = "Grade retrieved successfully"
        ),

        @ApiResponse(
            responseCode = "400",
            description = "Invalid identifier"
        ),

        @ApiResponse(
            responseCode = "401",
            description = "Authentication required"
        ),

        @ApiResponse(
            responseCode = "403",
            description = "Access denied"
        ),

        @ApiResponse(
            responseCode = "404",
            description = "Grade or student profile not found"
        ),

        @ApiResponse(
            responseCode = "502",
            description = "Invalid Auth Service response"
        ),

        @ApiResponse(
            responseCode = "503",
            description = "Auth Service unavailable"
        )
    })
    public ResponseEntity<GradeResponse> getGradeById(

            @PathVariable
            Long gradeId,

            @Parameter(hidden = true)
            @AuthenticationPrincipal
            Jwt jwt

    ) {

        return ResponseEntity.ok(

            gradeService.getGradeById(
                gradeId,
                jwt
            )
        );
    }

    // ========================================
    // GET MY GRADES
    // ========================================

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(
        summary = "Get my grades",
        description = "Returns grades of the authenticated student."
    )
    @ApiResponses({

        @ApiResponse(
            responseCode = "200",
            description = "Student grades retrieved successfully"
        ),

        @ApiResponse(
            responseCode = "401",
            description = "Authentication required"
        ),

        @ApiResponse(
            responseCode = "403",
            description = "Student access required"
        ),

        @ApiResponse(
            responseCode = "404",
            description = "Student profile not found"
        ),

        @ApiResponse(
            responseCode = "502",
            description = "Invalid Auth Service response"
        ),

        @ApiResponse(
            responseCode = "503",
            description = "Auth Service unavailable"
        )
    })
    public ResponseEntity<List<GradeResponse>> getMyGrades(

            @Parameter(hidden = true)
            @AuthenticationPrincipal
            Jwt jwt

    ) {

        return ResponseEntity.ok(
            gradeService.getMyGrades(jwt)
        );
    }

    // ========================================
    // GET GRADES BY STUDENT
    // ========================================

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get grades by student ID")
    @ApiResponses({

        @ApiResponse(
            responseCode = "200",
            description = "Grades retrieved successfully"
        ),

        @ApiResponse(
            responseCode = "400",
            description = "Invalid student identifier"
        ),

        @ApiResponse(
            responseCode = "401",
            description = "Authentication required"
        ),

        @ApiResponse(
            responseCode = "403",
            description = "Administrator access required"
        )
    })
    public ResponseEntity<List<GradeResponse>>
            getGradesByStudent(

            @PathVariable
            Long studentId,

            @Parameter(hidden = true)
            @AuthenticationPrincipal
            Jwt jwt

    ) {

        return ResponseEntity.ok(

            gradeService.getGradesByStudent(
                studentId,
                jwt
            )
        );
    }

    // ========================================
    // GET GRADES BY COURSE
    // ========================================

    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get grades by course ID")
    @ApiResponses({

        @ApiResponse(
            responseCode = "200",
            description = "Grades retrieved successfully"
        ),

        @ApiResponse(
            responseCode = "400",
            description = "Invalid course identifier"
        ),

        @ApiResponse(
            responseCode = "401",
            description = "Authentication required"
        ),

        @ApiResponse(
            responseCode = "403",
            description = "Administrator access required"
        )
    })
    public ResponseEntity<List<GradeResponse>>
            getGradesByCourse(

            @PathVariable
            Long courseId,

            @Parameter(hidden = true)
            @AuthenticationPrincipal
            Jwt jwt

    ) {

        return ResponseEntity.ok(

            gradeService.getGradesByCourse(
                courseId,
                jwt
            )
        );
    }
}
