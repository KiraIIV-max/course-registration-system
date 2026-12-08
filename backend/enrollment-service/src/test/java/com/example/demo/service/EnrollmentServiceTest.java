package com.example.demo.service;

import com.example.demo.client.AuthClient;
import com.example.demo.client.CourseClient;

import com.example.demo.dto.EnrollmentResponse;
import com.example.demo.dto.StudentProfileResponse;
import com.example.demo.dto.CourseAvailabilityResponse;

import com.example.demo.entity.Enrollment;
import com.example.demo.entity.EnrollmentStatus;

import feign.FeignException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;

import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.test.util.ReflectionTestUtils;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;

import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    private static final String INTERNAL_KEY =
            "enrollment-test-key-only";

    private static final Long STUDENT_ID = 100L;

    private static final Long COURSE_ID = 10L;

    private static final Long ENROLLMENT_ID = 1L;

    @Mock
    private EnrollmentTransactionService transactionService;

    @Mock
    private AuthClient authClient;

    @Mock
    private CourseClient courseClient;

    @Mock
    private PlatformTransactionManager transactionManager;

    private EnrollmentService enrollmentService;

    private Jwt studentJwt;

    private Jwt adminJwt;

    private Enrollment enrollment;

    private StudentProfileResponse studentProfile;

    @BeforeEach
    void setUp() {

        enrollmentService = new EnrollmentService(
                transactionService,
                authClient,
                courseClient,
                transactionManager,
                INTERNAL_KEY
        );

        studentJwt = createJwt(
                "student-token",
                "STUDENT",
                "5"
        );

        adminJwt = createJwt(
                "admin-token",
                "ADMIN",
                "1"
        );

        studentProfile = new StudentProfileResponse(
                STUDENT_ID,
                5L,
                "ST100",
                "Test Student",
                "Computer Science",
                3
        );

        enrollment = new Enrollment(
                STUDENT_ID,
                COURSE_ID
        );

        ReflectionTestUtils.setField(
                enrollment,
                "id",
                ENROLLMENT_ID
        );
    }

    // ==========================================
    // TEST 01 - STUDENT ENROLLMENT
    // ==========================================

    @Test
    void shouldEnrollStudentSuccessfully() {

        mockStudentProfile();

        mockPendingEnrollment();

        mockTransaction();

        mockSuccessfulReservation();

        EnrollmentResponse response =
                enrollmentService.enroll(
                        null,
                        COURSE_ID,
                        studentJwt
                );

        assertEquals(
                EnrollmentStatus.ENROLLED,
                response.status()
        );

        assertEquals(
                STUDENT_ID,
                response.studentId()
        );

        assertEquals(
                COURSE_ID,
                response.courseId()
        );

        assertNotNull(response.enrolledAt());

        verify(courseClient).reserveSeat(
                COURSE_ID,
                enrollment.getReservationId(),
                INTERNAL_KEY
        );

        verify(transactionService)
                .confirmEnrollment(ENROLLMENT_ID);
    }

    // ==========================================
    // TEST 02 - ADMIN ENROLLMENT
    // ==========================================

    @Test
    void shouldAllowAdminToEnrollStudent() {

        when(authClient.getStudentById(
                STUDENT_ID,
                "Bearer admin-token"
        )).thenReturn(studentProfile);

        mockPendingEnrollment();

        mockTransaction();

        mockSuccessfulReservation();

        EnrollmentResponse response =
                enrollmentService.enroll(
                        STUDENT_ID,
                        COURSE_ID,
                        adminJwt
                );

        assertEquals(
                EnrollmentStatus.ENROLLED,
                response.status()
        );

        assertEquals(
                STUDENT_ID,
                response.studentId()
        );

        verify(authClient).getStudentById(
                STUDENT_ID,
                "Bearer admin-token"
        );
    }

    // ==========================================
    // TEST 03 - STUDENT OWNERSHIP
    // ==========================================

    @Test
    void shouldRejectEnrollmentForAnotherStudent() {

        mockStudentProfile();

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> enrollmentService.enroll(
                                999L,
                                COURSE_ID,
                                studentJwt
                        )
                );

        assertEquals(
                HttpStatus.FORBIDDEN,
                exception.getStatusCode()
        );

        verifyNoInteractions(
                transactionService,
                courseClient
        );
    }

    // ==========================================
    // TEST 04 - INVALID COURSE ID
    // ==========================================

    @Test
    void shouldRejectInvalidCourseId() {

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> enrollmentService.enroll(
                                null,
                                -1L,
                                studentJwt
                        )
                );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verifyNoInteractions(
                authClient,
                transactionService,
                courseClient
        );
    }

    // ==========================================
    // TEST 05 - ADMIN WITHOUT STUDENT ID
    // ==========================================

    @Test
    void shouldRequireStudentIdForAdmin() {

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> enrollmentService.enroll(
                                null,
                                COURSE_ID,
                                adminJwt
                        )
                );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verifyNoInteractions(
                authClient,
                transactionService,
                courseClient
        );
    }

    // ==========================================
    // TEST 06 - DUPLICATE ENROLLMENT
    // ==========================================

    @Test
    void shouldNotReserveAgainForConfirmedEnrollment() {

        enrollment.confirmEnrollment();

        mockStudentProfile();

        mockPendingEnrollment();

        mockTransaction();

        EnrollmentResponse response =
                enrollmentService.enroll(
                        null,
                        COURSE_ID,
                        studentJwt
                );

        assertEquals(
                EnrollmentStatus.ENROLLED,
                response.status()
        );

        verifyNoInteractions(courseClient);

        verify(transactionService, never())
                .confirmEnrollment(anyLong());
    }

    // ==========================================
    // TEST 07 - COURSE NOT FOUND
    // ==========================================

    @Test
    void shouldHandleCourseNotFound() {

        mockStudentProfile();

        mockPendingEnrollment();

        mockTransaction();

        mockCourseReservationError(404);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> enrollmentService.enroll(
                                null,
                                COURSE_ID,
                                studentJwt
                        )
                );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        assertEquals(
                EnrollmentStatus.PENDING,
                enrollment.getStatus()
        );

        verify(transactionService, never())
                .confirmEnrollment(anyLong());
    }

    // ==========================================
    // TEST 08 - COURSE CAPACITY CONFLICT
    // ==========================================

    @Test
    void shouldHandleFullCourse() {

        mockStudentProfile();

        mockPendingEnrollment();

        mockTransaction();

        mockCourseReservationError(409);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> enrollmentService.enroll(
                                null,
                                COURSE_ID,
                                studentJwt
                        )
                );

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode()
        );

        verify(transactionService, never())
                .confirmEnrollment(anyLong());
    }

    // ==========================================
    // TEST 09 - COURSE SERVICE UNAVAILABLE
    // ==========================================

    @Test
    void shouldHandleUnavailableCourseService() {

        mockStudentProfile();

        mockPendingEnrollment();

        mockTransaction();

        mockCourseReservationError(503);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> enrollmentService.enroll(
                                null,
                                COURSE_ID,
                                studentJwt
                        )
                );

        assertEquals(
                HttpStatus.SERVICE_UNAVAILABLE,
                exception.getStatusCode()
        );

        assertEquals(
                EnrollmentStatus.PENDING,
                enrollment.getStatus()
        );

        verify(transactionService, never())
                .confirmEnrollment(anyLong());
    }

    // ==========================================
    // TEST 10 - RETRY WITH SAME RESERVATION ID
    // ==========================================

    @Test
    void shouldReuseReservationIdAfterTimeout() {

        mockStudentProfile();

        mockPendingEnrollment();

        mockTransaction();

        var originalReservationId =
                enrollment.getReservationId();

        FeignException timeout =
                mock(FeignException.class);

        when(timeout.status()).thenReturn(-1);

        when(courseClient.reserveSeat(
                COURSE_ID,
                originalReservationId,
                INTERNAL_KEY
        ))
                .thenThrow(timeout)
                .thenReturn(successfulAvailability());

        when(transactionService.confirmEnrollment(
                ENROLLMENT_ID
        )).thenAnswer(invocation -> {

            enrollment.confirmEnrollment();

            return enrollment;
        });

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> enrollmentService.enroll(
                                null,
                                COURSE_ID,
                                studentJwt
                        )
                );

        assertEquals(
                HttpStatus.SERVICE_UNAVAILABLE,
                exception.getStatusCode()
        );

        EnrollmentResponse response =
                enrollmentService.enroll(
                        null,
                        COURSE_ID,
                        studentJwt
                );

        assertEquals(
                EnrollmentStatus.ENROLLED,
                response.status()
        );

        assertEquals(
                originalReservationId,
                enrollment.getReservationId()
        );

        verify(courseClient, times(2))
                .reserveSeat(
                        COURSE_ID,
                        originalReservationId,
                        INTERNAL_KEY
                );

        verify(transactionService, times(1))
                .confirmEnrollment(ENROLLMENT_ID);
    }

    // ==========================================
    // TEST 11 - SUCCESSFUL WITHDRAWAL
    // ==========================================

    @Test
    void shouldWithdrawStudentSuccessfully() {

        enrollment.confirmEnrollment();

        enrollment.startWithdrawal();

        mockStudentProfile();

        mockWithdrawal();

        mockTransaction();

        when(courseClient.releaseSeat(
                COURSE_ID,
                enrollment.getReservationId(),
                INTERNAL_KEY
        )).thenReturn(
                new CourseAvailabilityResponse(
                        COURSE_ID,
                        "CS101",
                        30,
                        0,
                        30,
                        true
                )
        );

        enrollmentService.withdraw(
                null,
                COURSE_ID,
                studentJwt
        );

        verify(courseClient).releaseSeat(
                COURSE_ID,
                enrollment.getReservationId(),
                INTERNAL_KEY
        );

        verify(transactionService)
                .completeWithdrawal(ENROLLMENT_ID);
    }

    // ==========================================
    // TEST 12 - FAILED WITHDRAWAL
    // ==========================================

    @Test
    void shouldPreserveWithdrawalWhenCourseServiceFails() {

        enrollment.confirmEnrollment();

        enrollment.startWithdrawal();

        mockStudentProfile();

        mockWithdrawal();

        mockTransaction();

        FeignException failure =
                mock(FeignException.class);

        when(failure.status()).thenReturn(503);

        when(courseClient.releaseSeat(
                COURSE_ID,
                enrollment.getReservationId(),
                INTERNAL_KEY
        )).thenThrow(failure);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> enrollmentService.withdraw(
                                null,
                                COURSE_ID,
                                studentJwt
                        )
                );

        assertEquals(
                HttpStatus.SERVICE_UNAVAILABLE,
                exception.getStatusCode()
        );

        assertEquals(
                EnrollmentStatus.WITHDRAWING,
                enrollment.getStatus()
        );

        verify(transactionService, never())
                .completeWithdrawal(anyLong());
    }

    // ==========================================
    // TEST 13 - GET MY ENROLLMENTS
    // ==========================================

    @Test
    void shouldReturnStudentOwnEnrollments() {

        enrollment.confirmEnrollment();

        mockStudentProfile();

        when(transactionService.getStudentEnrollments(
                STUDENT_ID
        )).thenReturn(List.of(enrollment));

        List<EnrollmentResponse> responses =
                enrollmentService.getMyEnrollments(
                        studentJwt
                );

        assertEquals(1, responses.size());

        assertEquals(
                STUDENT_ID,
                responses.getFirst().studentId()
        );
    }

    // ==========================================
    // TEST 14 - STUDENT CANNOT GET ALL ENROLLMENTS
    // ==========================================

    @Test
    void shouldRejectStudentReadingAllEnrollments() {

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> enrollmentService.getAllEnrollments(
                                studentJwt
                        )
                );

        assertEquals(
                HttpStatus.FORBIDDEN,
                exception.getStatusCode()
        );

        verifyNoInteractions(transactionService);
    }

    // ==========================================
    // TEST 15 - ADMIN CAN GET ALL ENROLLMENTS
    // ==========================================

    @Test
    void shouldAllowAdminToReadAllEnrollments() {

        enrollment.confirmEnrollment();

        when(transactionService.getAllEnrollments())
                .thenReturn(List.of(enrollment));

        List<EnrollmentResponse> responses =
                enrollmentService.getAllEnrollments(
                        adminJwt
                );

        assertEquals(1, responses.size());

        assertEquals(
                ENROLLMENT_ID,
                responses.getFirst().id()
        );
    }

    // ==========================================
    // TEST 16 - ACCESS ANOTHER ENROLLMENT
    // ==========================================

    @Test
    void shouldRejectAccessToAnotherStudentEnrollment() {

        Enrollment anotherEnrollment =
                new Enrollment(999L, COURSE_ID);

        ReflectionTestUtils.setField(
                anotherEnrollment,
                "id",
                2L
        );

        mockStudentProfile();

        when(transactionService.getEnrollmentById(2L))
                .thenReturn(anotherEnrollment);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> enrollmentService.getEnrollmentById(
                                2L,
                                studentJwt
                        )
                );

        assertEquals(
                HttpStatus.FORBIDDEN,
                exception.getStatusCode()
        );
    }

    // ==========================================
    // TEST 17 - AUTH SERVICE UNAVAILABLE
    // ==========================================

    @Test
    void shouldHandleUnavailableAuthService() {

        FeignException failure =
                mock(FeignException.class);

        when(failure.status()).thenReturn(503);

        when(authClient.getMyProfile(
                "Bearer student-token"
        )).thenThrow(failure);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> enrollmentService.enroll(
                                null,
                                COURSE_ID,
                                studentJwt
                        )
                );

        assertEquals(
                HttpStatus.SERVICE_UNAVAILABLE,
                exception.getStatusCode()
        );

        verifyNoInteractions(
                transactionService,
                courseClient
        );
    }

    // ==========================================
    // TEST 18 - STUDENT PROFILE NOT FOUND
    // ==========================================

    @Test
    void shouldRejectMissingStudentProfile() {

        FeignException failure =
                mock(FeignException.class);

        when(failure.status()).thenReturn(404);

        when(authClient.getMyProfile(
                "Bearer student-token"
        )).thenThrow(failure);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> enrollmentService.enroll(
                                null,
                                COURSE_ID,
                                studentJwt
                        )
                );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        verifyNoInteractions(
                transactionService,
                courseClient
        );
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================

    private Jwt createJwt(
            String token,
            String role,
            String subject
    ) {

        return Jwt.withTokenValue(token)
                .header("alg", "HS256")
                .claim("sub", subject)
                .claim("role", role)
                .claim("iss", "auth-service")
                .build();
    }

    private void mockStudentProfile() {

        when(authClient.getMyProfile(
                "Bearer student-token"
        )).thenReturn(studentProfile);
    }

    private void mockPendingEnrollment() {

        when(transactionService.createPendingEnrollment(
                STUDENT_ID,
                COURSE_ID
        )).thenReturn(enrollment);

        when(transactionService.findEnrollmentForUpdate(
                ENROLLMENT_ID
        )).thenReturn(enrollment);
    }

    private void mockTransaction() {

        when(transactionManager.getTransaction(any()))
                .thenAnswer(invocation ->
                        new SimpleTransactionStatus()
                );
    }

    private CourseAvailabilityResponse
    successfulAvailability() {

        return new CourseAvailabilityResponse(
                COURSE_ID,
                "CS101",
                30,
                1,
                29,
                true
        );
    }

    private void mockSuccessfulReservation() {

        when(courseClient.reserveSeat(
                COURSE_ID,
                enrollment.getReservationId(),
                INTERNAL_KEY
        )).thenReturn(successfulAvailability());

        when(transactionService.confirmEnrollment(
                ENROLLMENT_ID
        )).thenAnswer(invocation -> {

            enrollment.confirmEnrollment();

            return enrollment;
        });
    }

    private void mockCourseReservationError(int status) {

        FeignException failure =
                mock(FeignException.class);

        when(failure.status()).thenReturn(status);

        when(courseClient.reserveSeat(
                COURSE_ID,
                enrollment.getReservationId(),
                INTERNAL_KEY
        )).thenThrow(failure);
    }

    private void mockWithdrawal() {

        when(transactionService.startWithdrawal(
                STUDENT_ID,
                COURSE_ID
        )).thenReturn(enrollment);

        when(transactionService.findEnrollmentForUpdate(
                ENROLLMENT_ID
        )).thenReturn(enrollment);
    }
}
