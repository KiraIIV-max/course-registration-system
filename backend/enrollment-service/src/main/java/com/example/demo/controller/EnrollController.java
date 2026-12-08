package com.example.demo.controller;

import com.example.demo.dto.EnrollRequest;
import com.example.demo.dto.EnrollmentResponse;

import com.example.demo.exception.ErrorResponse;

import com.example.demo.service.EnrollmentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")

@Tag(
        name = "Enrollments",
        description = """
                Student course enrollment, withdrawal,
                and enrollment management operations.
                """
)

@SecurityRequirement(name = "bearerAuth")

public class EnrollController {

    private final EnrollmentService enrollmentService;

    public EnrollController(
            EnrollmentService enrollmentService
    ) {

        this.enrollmentService = enrollmentService;
    }

    // ==========================================
    // ENROLL STUDENT
    // ==========================================

    @Operation(

            summary = "Enroll a student in a course",

            description = """
                    Registers a student in a course.

                    STUDENT:
                    Can enroll only in their own account.
                    Student ID is resolved from Auth Service.

                    ADMIN:
                    Must provide the target student ID.

                    Business Rules:

                    - Student must exist.
                    - Course must exist.
                    - Course must have available seats for a new reservation.
                    - Duplicate enrollment must not consume another seat.
                    - Existing successful enrollment is returned
                      when the same operation is repeated.
                    - Pending enrollments can be retried.
                    """
    )

    @ApiResponses({

            @ApiResponse(
                    responseCode = "200",
                    description = "Enrollment completed successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = EnrollmentResponse.class
                            ),
                            examples = @ExampleObject(
                                    name = "Successful enrollment",
                                    value = """
                                            {
                                              "id": 15,
                                              "studentId": 5,
                                              "courseId": 10,
                                              "status": "ENROLLED",
                                              "enrolledAt": "2026-12-06T22:30:00Z",
                                              "createdAt": "2026-12-06T22:29:59Z"
                                            }
                                            """
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request or missing student ID for admin",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "401",
                    description = "Missing or invalid JWT",
                    content = @Content
            ),

            @ApiResponse(
                    responseCode = "403",
                    description = "Student cannot enroll another student",
                    content = @Content
            ),

            @ApiResponse(
                    responseCode = "404",
                    description = "Student or course not found",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "409",
                    description = """
                            Course is full, withdrawal is in progress,
                            or another reservation conflict occurred.
                            """,
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "502",
                    description = "Invalid upstream response or internal authentication failure",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "503",
                    description = "Auth Service or Course Service is unavailable",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            )
    })

    @PostMapping
    public ResponseEntity<EnrollmentResponse> enroll(

            @io.swagger.v3.oas.annotations.parameters.RequestBody(

                    description = """
                            Student enrollment request.

                            Students can omit studentId.
                            Administrators must provide studentId.
                            """,

                    required = true,

                    content = @Content(

                            mediaType = "application/json",

                            schema = @Schema(
                                    implementation = EnrollRequest.class
                            ),

                            examples = {

                                    @ExampleObject(
                                            name = "Student Enrollment",
                                            value = """
                                                    {
                                                      "courseId": 10
                                                    }
                                                    """
                                    ),

                                    @ExampleObject(
                                            name = "Admin Enrollment",
                                            value = """
                                                    {
                                                      "studentId": 5,
                                                      "courseId": 10
                                                    }
                                                    """
                                    )
                            }
                    )
            )

            @Valid @RequestBody EnrollRequest request,

            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt
    ) {

        EnrollmentResponse response =
                enrollmentService.enroll(

                        request.studentId(),

                        request.courseId(),

                        jwt
                );

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // WITHDRAW STUDENT
    // ==========================================

    @Operation(

            summary = "Withdraw a student from a course",

            description = """
                    Withdraws a student from an enrolled course.

                    STUDENT:
                    Can withdraw only from their own enrollment.

                    ADMIN:
                    Must provide the target student ID.

                    Business Rules:

                    - Enrollment must exist.
                    - Pending enrollment cannot be withdrawn.
                    - Reserved seat must be released.
                    - Enrollment is deleted after successful seat release.
                    - Incomplete withdrawal can be retried manually.
                    """
    )

    @ApiResponses({

            @ApiResponse(
                    responseCode = "204",
                    description = "Withdrawal completed successfully",
                    content = @Content
            ),

            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid course ID or student ID",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "401",
                    description = "Missing or invalid JWT",
                    content = @Content
            ),

            @ApiResponse(
                    responseCode = "403",
                    description = "Access to the requested student is denied",
                    content = @Content
            ),

            @ApiResponse(
                    responseCode = "404",
                    description = "Student, enrollment, course or reservation not found",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "409",
                    description = "Enrollment is pending or withdrawal conflict occurred",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "502",
                    description = "Invalid upstream response or internal authentication failure",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "503",
                    description = "Required microservice is unavailable",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            )
    })

    @DeleteMapping("/withdraw")
    public ResponseEntity<Void> withdraw(

            @Parameter(
                    description = "Course identifier",
                    example = "10",
                    required = true
            )

            @RequestParam("courseId")
            Long courseId,

            @Parameter(
                    description = """
                            Student profile identifier.
                            Required for ADMIN and optional for STUDENT.
                            """,
                    example = "5"
            )

            @RequestParam(
                    value = "studentId",
                    required = false
            )
            Long studentId,

            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt
    ) {

        enrollmentService.withdraw(

                studentId,

                courseId,

                jwt
        );

        return ResponseEntity.noContent().build();
    }

    // ==========================================
    // GET MY ENROLLMENTS - STUDENT
    // ==========================================

    @Operation(

            summary = "Get my enrollments",

            description = """
                    Returns all enrollments belonging to
                    the authenticated student.

                    Required Role: STUDENT.

                    Student identity is resolved through
                    Auth Service using JWT authentication.

                    Returns an empty list when no enrollments exist.
                    """
    )

    @ApiResponses({

            @ApiResponse(
                    responseCode = "200",
                    description = "Student enrollments retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(
                                    schema = @Schema(
                                            implementation = EnrollmentResponse.class
                                    )
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid resolved student identifier",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "401",
                    description = "Missing or invalid JWT",
                    content = @Content
            ),

            @ApiResponse(
                    responseCode = "403",
                    description = "Student role is required or profile access denied",
                    content = @Content
            ),

            @ApiResponse(
                    responseCode = "404",
                    description = "Student profile not found",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "503",
                    description = "Auth Service is unavailable",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            )
    })

    @GetMapping("/me")
    public ResponseEntity<List<EnrollmentResponse>>
    getMyEnrollments(

            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt
    ) {

        return ResponseEntity.ok(
                enrollmentService.getMyEnrollments(jwt)
        );
    }

    // ==========================================
    // GET ALL ENROLLMENTS - ADMIN
    // ==========================================

    @Operation(

            summary = "Get all enrollments",

            description = """
                    Returns all enrollment records.

                    Required Role: ADMIN.

                    Includes PENDING, ENROLLED,
                    and WITHDRAWING records.

                    Returns an empty list when no records exist.
                    """
    )

    @ApiResponses({

            @ApiResponse(
                    responseCode = "200",
                    description = "All enrollments retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(
                                    schema = @Schema(
                                            implementation = EnrollmentResponse.class
                                    )
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "401",
                    description = "Missing or invalid JWT",
                    content = @Content
            ),

            @ApiResponse(
                    responseCode = "403",
                    description = "Admin role is required",
                    content = @Content
            )
    })

    @GetMapping
    public ResponseEntity<List<EnrollmentResponse>>
    getAllEnrollments(

            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt
    ) {

        return ResponseEntity.ok(
                enrollmentService.getAllEnrollments(jwt)
        );
    }

    // ==========================================
    // GET ENROLLMENT BY ID
    // ==========================================

    @Operation(

            summary = "Get enrollment by ID",

            description = """
                    Returns an enrollment using its unique identifier.

                    ADMIN:
                    Can retrieve any enrollment.

                    STUDENT:
                    Can retrieve only their own enrollment.
                    """
    )

    @ApiResponses({

            @ApiResponse(
                    responseCode = "200",
                    description = "Enrollment retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = EnrollmentResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid enrollment or resolved student identifier",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "401",
                    description = "Missing or invalid JWT",
                    content = @Content
            ),

            @ApiResponse(
                    responseCode = "403",
                    description = "Student does not own the enrollment",
                    content = @Content
            ),

            @ApiResponse(
                    responseCode = "404",
                    description = "Enrollment or student profile not found",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "503",
                    description = "Auth Service is unavailable during student verification",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            )
    })

    @GetMapping("/{enrollmentId}")
    public ResponseEntity<EnrollmentResponse>
    getEnrollmentById(

            @Parameter(
                    description = "Unique enrollment identifier",
                    example = "15",
                    required = true
            )

            @PathVariable("enrollmentId")
            Long enrollmentId,

            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt
    ) {

        return ResponseEntity.ok(
                enrollmentService.getEnrollmentById(
                        enrollmentId,
                        jwt
                )
        );
    }

    // ==========================================
    // GET STUDENT ENROLLMENTS - ADMIN
    // ==========================================

    @Operation(

            summary = "Get enrollments by student ID",

            description = """
                    Returns enrollment records associated
                    with the specified student profile identifier.

                    Required Role: ADMIN.

                    Returns an empty list when no matching
                    enrollments exist.

                    Does not independently verify student existence.
                    """
    )

    @ApiResponses({

            @ApiResponse(
                    responseCode = "200",
                    description = "Student enrollments retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(
                                    schema = @Schema(
                                            implementation = EnrollmentResponse.class
                                    )
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid student ID",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "401",
                    description = "Missing or invalid JWT",
                    content = @Content
            ),

            @ApiResponse(
                    responseCode = "403",
                    description = "Admin role is required",
                    content = @Content
            )
    })

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<EnrollmentResponse>>
    getStudentEnrollments(

            @Parameter(
                    description = "Student profile identifier",
                    example = "5",
                    required = true
            )

            @PathVariable("studentId")
            Long studentId,

            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt
    ) {

        return ResponseEntity.ok(
                enrollmentService.getStudentEnrollments(
                        studentId,
                        jwt
                )
        );
    }

    // ==========================================
    // GET COURSE ENROLLMENTS - ADMIN
    // ==========================================

    @Operation(

            summary = "Get enrollments by course ID",

            description = """
                    Returns enrollment records associated
                    with the specified course identifier.

                    Required Role: ADMIN.

                    Returns an empty list when no matching
                    enrollments exist.

                    Does not independently verify course existence.
                    """
    )

    @ApiResponses({

            @ApiResponse(
                    responseCode = "200",
                    description = "Course enrollments retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(
                                    schema = @Schema(
                                            implementation = EnrollmentResponse.class
                                    )
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid course ID",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "401",
                    description = "Missing or invalid JWT",
                    content = @Content
            ),

            @ApiResponse(
                    responseCode = "403",
                    description = "Admin role is required",
                    content = @Content
            )
    })

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<EnrollmentResponse>>
    getCourseEnrollments(

            @Parameter(
                    description = "Course identifier",
                    example = "10",
                    required = true
            )

            @PathVariable("courseId")
            Long courseId,

            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt
    ) {

        return ResponseEntity.ok(
                enrollmentService.getCourseEnrollments(
                        courseId,
                        jwt
                )
        );
    }
}
