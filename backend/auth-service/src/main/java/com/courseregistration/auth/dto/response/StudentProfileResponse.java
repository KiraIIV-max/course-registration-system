
package com.courseregistration.auth.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Student academic profile information")
public record StudentProfileResponse(

    @Schema(
            description = "Student profile ID",
            example = "9"
    )
    Long id,

    @Schema(
            description = "Associated user account ID",
            example = "13"
    )
    Long userId,

    @Schema(example = "20260001")
    String studentNumber,

    @Schema(example = "Ahmed Ali")
    String fullName,

    @Schema(example = "Computer Science")
    String department,

    @Schema(example = "3")
    Integer academicLevel

) {}
