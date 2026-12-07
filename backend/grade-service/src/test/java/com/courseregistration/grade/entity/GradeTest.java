package com.courseregistration.grade.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class GradeTest {

    @Test
    void shouldCreateValidGrade() {

        Grade grade = new Grade(
            10L, 5L, 20L,
            new BigDecimal("85.50")
        );

        assertEquals(10L, grade.getEnrollmentId());
        assertEquals(5L, grade.getStudentId());
        assertEquals(20L, grade.getCourseId());
        assertEquals(
            new BigDecimal("85.50"),
            grade.getScore()
        );
    }

    @Test
    void shouldAcceptZeroScore() {

        Grade grade = new Grade(
            10L, 5L, 20L,
            BigDecimal.ZERO
        );

        assertEquals(BigDecimal.ZERO, grade.getScore());
    }

    @Test
    void shouldAcceptMaximumScore() {

        Grade grade = new Grade(
            10L, 5L, 20L,
            new BigDecimal("100.00")
        );

        assertEquals(
            new BigDecimal("100.00"),
            grade.getScore()
        );
    }

    @Test
    void shouldRejectNegativeScore() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new Grade(
                10L, 5L, 20L,
                new BigDecimal("-1")
            )
        );
    }

    @Test
    void shouldRejectScoreAboveMaximum() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new Grade(
                10L, 5L, 20L,
                new BigDecimal("101")
            )
        );
    }

    @Test
    void shouldRejectNullScore() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new Grade(10L, 5L, 20L, null)
        );
    }

    @Test
    void shouldRejectInvalidEnrollmentId() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new Grade(
                0L, 5L, 20L,
                new BigDecimal("85")
            )
        );
    }

    @Test
    void shouldRejectInvalidStudentId() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new Grade(
                10L, -1L, 20L,
                new BigDecimal("85")
            )
        );
    }

    @Test
    void shouldRejectInvalidCourseId() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new Grade(
                10L, 5L, null,
                new BigDecimal("85")
            )
        );
    }

    @Test
    void shouldRejectExcessDecimalPlaces() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new Grade(
                10L, 5L, 20L,
                new BigDecimal("85.555")
            )
        );
    }

    @Test
    void shouldUpdateScore() {

        Grade grade = new Grade(
            10L, 5L, 20L,
            new BigDecimal("85")
        );

        grade.updateScore(new BigDecimal("95.50"));

        assertEquals(
            new BigDecimal("95.50"),
            grade.getScore()
        );
    }

    @Test
    void shouldInitializeTimestamps() {

        Grade grade = new Grade(
            10L, 5L, 20L,
            new BigDecimal("85")
        );

        grade.onCreate();

        assertNotNull(grade.getCreatedAt());
        assertNotNull(grade.getUpdatedAt());

        assertEquals(
            grade.getCreatedAt(),
            grade.getUpdatedAt()
        );
    }
}
