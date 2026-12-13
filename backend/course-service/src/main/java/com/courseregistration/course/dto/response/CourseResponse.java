
package com.courseregistration.course.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Complete course information")
public record CourseResponse(

        @Schema(description = "Unique course ID", example = "1")
        Long id,

        @Schema(example = "CS301")
        String courseCode,

        @Schema(example = "Software Engineering II")
        String title,

        @Schema(example = "Software architecture and development")
        String description,

        @Schema(example = "3")
        Integer creditHours,

        @Schema(example = "40")
        Integer capacity,

        @Schema(example = "15")
        Integer seatsTaken,

        @Schema(example = "25")
        Integer availableSeats,

        @Schema(example = "true")
        boolean available,

        @Schema(example = "Dr. Ahmed Ali")
        String instructorName,

        @Schema(example = "Fall 2026")
        String semester,

        boolean archived

) {
}
