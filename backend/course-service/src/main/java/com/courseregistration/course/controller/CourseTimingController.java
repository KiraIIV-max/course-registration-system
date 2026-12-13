
package com.courseregistration.course.controller;

import com.courseregistration.course.dto.request.CourseScheduleRequest;
import com.courseregistration.course.dto.request.RegistrationPeriodRequest;
import com.courseregistration.course.dto.response.CourseTimingResponse;
import com.courseregistration.course.exception.ErrorResponse;
import com.courseregistration.course.service.CourseTimingService;

import jakarta.validation.Valid;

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
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/courses")
@Tag(
        name = "Course Timing",
        description = "Course schedules and registration periods"
)
@SecurityRequirement(name = "bearerAuth")
public class CourseTimingController {

    private final CourseTimingService courseTimingService;

    public CourseTimingController(
            CourseTimingService courseTimingService) {

        this.courseTimingService = courseTimingService;
    }

    @Operation(
            summary = "Get course schedule",
            description = """
                    Retrieves the course schedule and timing information.

                    Required roles: ADMIN or STUDENT.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Course schedule retrieved successfully"),
            @ApiResponse(responseCode = "400",
                    description = "Invalid course ID",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401",
                    description = "Authentication required",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403",
                    description = "Access denied",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404",
                    description = "Course not found",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503",
                    description = "Account validation unavailable",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class)))
    })
    @GetMapping("/{courseId}/schedule")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<CourseTimingResponse> getSchedule(

            @Parameter(description = "Course ID", example = "1")
            @PathVariable Long courseId) {

        return ResponseEntity.ok(
                courseTimingService.getTiming(courseId)
        );
    }

    @Operation(
            summary = "Update course schedule",
            description = """
                    Updates the day of the week and lecture times.

                    Start time must be before end time.
                    Existing seat reservations may restrict schedule changes.

                    Required role: ADMIN.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Course schedule updated successfully"),
            @ApiResponse(responseCode = "400",
                    description = "Invalid or incomplete schedule, or students already enrolled",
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
                    description = "Course not found",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409",
                    description = "Database constraint conflict",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503",
                    description = "Account validation unavailable",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class)))
    })
    @PutMapping("/{courseId}/schedule")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CourseTimingResponse> updateSchedule(

            @Parameter(description = "Course ID", example = "1")
            @PathVariable Long courseId,

            @Valid @RequestBody
            CourseScheduleRequest request) {

        return ResponseEntity.ok(
                courseTimingService.updateSchedule(
                        courseId,
                        request
                )
        );
    }

    @Operation(
            summary = "Get course registration period",
            description = """
                    Retrieves the registration start and end times
                    together with the course timing information.

                    Required roles: ADMIN or STUDENT.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Registration period retrieved successfully"),
            @ApiResponse(responseCode = "400",
                    description = "Invalid course ID",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401",
                    description = "Authentication required",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403",
                    description = "Access denied",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404",
                    description = "Course not found",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503",
                    description = "Account validation unavailable",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class)))
    })
    @GetMapping("/{courseId}/registration-period")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<CourseTimingResponse> getRegistrationPeriod(

            @Parameter(description = "Course ID", example = "1")
            @PathVariable Long courseId) {

        return ResponseEntity.ok(
                courseTimingService.getTiming(courseId)
        );
    }

    @Operation(
            summary = "Update course registration period",
            description = """
                    Updates the period during which students
                    can register for the course.

                    Registration start must be before registration end.

                    Required role: ADMIN.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Registration period updated successfully"),
            @ApiResponse(responseCode = "400",
                    description = "Invalid registration period",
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
                    description = "Course not found",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409",
                    description = "Database constraint conflict",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503",
                    description = "Account validation unavailable",
                    content = @Content(schema = @Schema(
                            implementation = ErrorResponse.class)))
    })
    @PutMapping("/{courseId}/registration-period")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CourseTimingResponse> updateRegistrationPeriod(

            @Parameter(description = "Course ID", example = "1")
            @PathVariable Long courseId,

            @Valid @RequestBody
            RegistrationPeriodRequest request) {

        return ResponseEntity.ok(
                courseTimingService.updateRegistrationPeriod(
                        courseId,
                        request
                )
        );
    }
}
