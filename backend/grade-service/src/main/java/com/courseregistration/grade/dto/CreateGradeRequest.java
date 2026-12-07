package com.courseregistration.grade.dto;

import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

public record CreateGradeRequest(

    @NotNull
    @Positive
    @Schema(example = "15")
    Long enrollmentId,

    @NotNull
    @DecimalMin("0.00")
    @DecimalMax("100.00")
    @Digits(integer = 3, fraction = 2)
    @Schema(example = "85.50")
    BigDecimal score

) {
}
