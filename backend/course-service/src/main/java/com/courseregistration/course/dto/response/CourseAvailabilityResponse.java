
package com.courseregistration.course.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Course capacity and seat availability")
public record CourseAvailabilityResponse(

        @Schema(example = "1")
        Long courseId,

        @Schema(example = "CS301")
        String courseCode,

        @Schema(
                description = "Maximum course capacity",
                example = "40"
        )
        Integer capacity,

        @Schema(
                description = "Number of occupied seats",
                example = "15"
        )
        Integer seatsTaken,

        @Schema(
                description = "Remaining available seats",
                example = "25"
        )
        Integer availableSeats,

        @Schema(
                description = "Whether the course has available seats",
                example = "true"
        )
        boolean available

) {
}
