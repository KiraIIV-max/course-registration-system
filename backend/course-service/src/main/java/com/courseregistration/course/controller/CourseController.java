
package com.courseregistration.course.controller;

import com.courseregistration.course.dto.request.CreateCourseRequest;
import com.courseregistration.course.dto.request.UpdateCourseRequest;
import com.courseregistration.course.dto.response.CourseResponse;
import com.courseregistration.course.dto.response.CourseAvailabilityResponse;
import com.courseregistration.course.exception.ErrorResponse;
import com.courseregistration.course.service.CourseService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@Tag(
        name = "Course Management",
        description = "Course catalog, search, capacity and administration"
)
@SecurityRequirement(name = "bearerAuth")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    // CREATE COURSE

    @Operation(
            summary = "Create a course",
            description = """
                    Creates a new course with a unique course code,
                    positive credit hours and positive capacity.

                    Required role: ADMIN.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Course created successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid course data or business rule violation",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication required",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Administrator access required",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Course code already exists",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "503",
                    description = "Required service temporarily unavailable",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            )
    })
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CourseResponse> createCourse(
            @Valid @RequestBody CreateCourseRequest request) {

        CourseResponse response =
                courseService.createCourse(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET ALL COURSES / SEARCH / FILTER

    @Operation(
            summary = "Search and list courses",
            description = """
                    Returns courses matching the optional filters.
                    If no filters are supplied, returns all courses.

                    Required roles: ADMIN or STUDENT.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Courses retrieved successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid search parameters",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication required",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Access denied",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "503",
                    description = "Required service temporarily unavailable",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            )
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<List<CourseResponse>> getAllCourses(

            @Parameter(
                    description = "Course search keyword",
                    example = "Software"
            )
            @RequestParam(name = "keyword", required = false)
            String keyword,

            @Parameter(
                    description = "Academic semester",
                    example = "Fall 2026"
            )
            @RequestParam(name = "semester", required = false)
            String semester,

            @Parameter(
                    description = "Filter by seat availability",
                    example = "true"
            )
            @RequestParam(name = "available", required = false)
            Boolean available,

            @Parameter(
                    description = "Number of credit hours",
                    example = "3"
            )
            @RequestParam(name = "creditHours", required = false)
            Integer creditHours,

            @Parameter(
                    description = "Course instructor name",
                    example = "Dr. Ahmed Ali"
            )
            @RequestParam(name = "instructorName", required = false)
            String instructorName) {

        List<CourseResponse> courses =
                courseService.searchCourses(
                        keyword,
                        semester,
                        available,
                        creditHours,
                        instructorName
                );

        return ResponseEntity.ok(courses);
    }

    // GET COURSE BY ID

    @Operation(
            summary = "Get course by ID",
            description = """
                    Retrieves a course using its unique identifier.

                    Required roles: ADMIN or STUDENT.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Course retrieved successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid course ID",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication required",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Access denied",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Course not found",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "503",
                    description = "Required service temporarily unavailable",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            )
    })
    @GetMapping("/{courseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<CourseResponse> getCourseById(

            @Parameter(description = "Course ID", example = "1")
            @PathVariable("courseId") Long courseId) {

        return ResponseEntity.ok(
                courseService.getCourseById(courseId)
        );
    }

    // UPDATE COURSE

    @Operation(
            summary = "Update course information",
            description = """
                    Updates an existing course.

                    Capacity cannot be lower than occupied seats.
                    Credit hours and semester can be changed only
                    when no occupied seats, active reservations,
                    enrollment records or grades remain.
                    Archived courses cannot be edited.
                    New credit-hour values cannot exceed 18.

                    Required role: ADMIN.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Course updated successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid course data, ID or prohibited academic changes",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication required",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Administrator access required",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Course not found",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Duplicate course code or capacity conflict",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "503",
                    description = "Required service temporarily unavailable",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            )
    })
    @PutMapping("/{courseId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CourseResponse> updateCourse(

            @Parameter(description = "Course ID", example = "1")
            @PathVariable("courseId") Long courseId,

            @Valid @RequestBody UpdateCourseRequest request) {

        return ResponseEntity.ok(
                courseService.updateCourse(courseId, request)
        );
    }

    // DELETE COURSE

    @Operation(
            summary = "Delete a course",
            description = """
                    Deletes an existing course.

                    Courses without occupied seats or enrollment records
                    are removed from the active catalog. Historical
                    course data and reservations are retained.

                    Required role: ADMIN.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Course deleted successfully",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid course ID",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication required",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Administrator access required",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Course not found",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Occupied seats, active reservations, existing enrollment records or database conflict",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "503",
                    description = "Required service temporarily unavailable",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            )
    })
    @DeleteMapping("/{courseId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCourse(

            @Parameter(description = "Course ID", example = "1")
            @PathVariable("courseId") Long courseId) {

        courseService.deleteCourse(courseId);

        return ResponseEntity.noContent().build();
    }

    // GET COURSE AVAILABILITY

    @Operation(
            summary = "Get course seat availability",
            description = """
                    Returns the course capacity, occupied seats
                    and remaining available seats.

                    Required roles: ADMIN or STUDENT.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Course availability retrieved successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid course ID",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication required",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Access denied",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Course not found",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "503",
                    description = "Required service temporarily unavailable",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))
            )
    })
    @GetMapping("/{courseId}/availability")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<CourseAvailabilityResponse> getCourseAvailability(

            @Parameter(description = "Course ID", example = "1")
            @PathVariable("courseId") Long courseId) {

        return ResponseEntity.ok(
                courseService.getCourseAvailability(courseId)
        );
    }
}
