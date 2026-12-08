package com.example.demo.entity;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EnrollmentTest {

    // ==========================================
    // TEST 01 - INITIAL STATUS
    // ==========================================

    @Test
    void shouldCreatePendingEnrollment() {

        Enrollment enrollment =
                new Enrollment(1L, 10L);

        assertEquals(
                EnrollmentStatus.PENDING,
                enrollment.getStatus()
        );

        assertEquals(
                1L,
                enrollment.getStudentId()
        );

        assertEquals(
                10L,
                enrollment.getCourseId()
        );

        assertNotNull(
                enrollment.getReservationId()
        );

        assertNotNull(
                enrollment.getCreatedAt()
        );

        assertNull(
                enrollment.getEnrolledAt()
        );
    }

    // ==========================================
    // TEST 02 - UNIQUE RESERVATION ID
    // ==========================================

    @Test
    void shouldGenerateUniqueReservationIds() {

        Enrollment first =
                new Enrollment(1L, 10L);

        Enrollment second =
                new Enrollment(2L, 10L);

        assertNotEquals(
                first.getReservationId(),
                second.getReservationId()
        );
    }

    // ==========================================
    // TEST 03 - CONFIRM ENROLLMENT
    // ==========================================

    @Test
    void shouldConfirmPendingEnrollment() {

        Enrollment enrollment =
                new Enrollment(1L, 10L);

        enrollment.confirmEnrollment();

        assertEquals(
                EnrollmentStatus.ENROLLED,
                enrollment.getStatus()
        );

        assertNotNull(
                enrollment.getEnrolledAt()
        );
    }

    // ==========================================
    // TEST 04 - DUPLICATE CONFIRMATION
    // ==========================================

    @Test
    void shouldRejectDuplicateConfirmation() {

        Enrollment enrollment =
                new Enrollment(1L, 10L);

        enrollment.confirmEnrollment();

        assertThrows(
                IllegalStateException.class,
                enrollment::confirmEnrollment
        );
    }

    // ==========================================
    // TEST 05 - START WITHDRAWAL
    // ==========================================

    @Test
    void shouldStartWithdrawal() {

        Enrollment enrollment =
                new Enrollment(1L, 10L);

        enrollment.confirmEnrollment();

        enrollment.startWithdrawal();

        assertEquals(
                EnrollmentStatus.WITHDRAWING,
                enrollment.getStatus()
        );
    }

    // ==========================================
    // TEST 06 - DUPLICATE WITHDRAWAL
    // ==========================================

    @Test
    void shouldAllowRepeatedWithdrawal() {

        Enrollment enrollment =
                new Enrollment(1L, 10L);

        enrollment.confirmEnrollment();

        enrollment.startWithdrawal();

        assertDoesNotThrow(
                enrollment::startWithdrawal
        );

        assertEquals(
                EnrollmentStatus.WITHDRAWING,
                enrollment.getStatus()
        );
    }

    // ==========================================
    // TEST 07 - WITHDRAW PENDING ENROLLMENT
    // ==========================================

    @Test
    void shouldRejectPendingEnrollmentWithdrawal() {

        Enrollment enrollment =
                new Enrollment(1L, 10L);

        assertThrows(
                IllegalStateException.class,
                enrollment::startWithdrawal
        );

        assertEquals(
                EnrollmentStatus.PENDING,
                enrollment.getStatus()
        );
    }

    // ==========================================
    // TEST 08 - CONFIRM WITHDRAWING ENROLLMENT
    // ==========================================

    @Test
    void shouldRejectConfirmingWithdrawingEnrollment() {

        Enrollment enrollment =
                new Enrollment(1L, 10L);

        enrollment.confirmEnrollment();

        enrollment.startWithdrawal();

        assertThrows(
                IllegalStateException.class,
                enrollment::confirmEnrollment
        );

        assertEquals(
                EnrollmentStatus.WITHDRAWING,
                enrollment.getStatus()
        );
    }

    // ==========================================
    // TEST 09 - PRESERVE RESERVATION ID
    // ==========================================

    @Test
    void shouldPreserveReservationIdDuringLifecycle() {

        Enrollment enrollment =
                new Enrollment(1L, 10L);

        UUID originalReservationId =
                enrollment.getReservationId();

        enrollment.confirmEnrollment();

        assertEquals(
                originalReservationId,
                enrollment.getReservationId()
        );

        enrollment.startWithdrawal();

        assertEquals(
                originalReservationId,
                enrollment.getReservationId()
        );
    }

    // ==========================================
    // TEST 10 - PRESERVE ENROLLMENT TIMESTAMP
    // ==========================================

    @Test
    void shouldPreserveEnrollmentTimestamp() {

        Enrollment enrollment =
                new Enrollment(1L, 10L);

        enrollment.confirmEnrollment();

        var originalTimestamp =
                enrollment.getEnrolledAt();

        enrollment.startWithdrawal();

        assertEquals(
                originalTimestamp,
                enrollment.getEnrolledAt()
        );
    }
}
