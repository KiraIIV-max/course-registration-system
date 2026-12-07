package com.example.demo.integration;

import com.example.demo.client.AuthClient;
import com.example.demo.client.CourseClient;

import com.example.demo.dto.CourseAvailabilityResponse;
import com.example.demo.dto.StudentProfileResponse;

import com.example.demo.entity.Enrollment;
import com.example.demo.entity.EnrollmentStatus;

import com.example.demo.repository.EnrollmentRepository;

import feign.FeignException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import java.nio.charset.StandardCharsets;

import java.time.Duration;
import java.time.Instant;

import java.util.Base64;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("test")
class EnrollmentIntegrationTest {

    private static final Long STUDENT_ID = 100L;

    private static final Long COURSE_ID = 10L;

    private static final String INTERNAL_KEY =
            "enrollment-test-key-only";

    private static final String BASE_PATH =
            "/api/enrollments";

    @LocalServerPort
    private int port;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @MockitoBean
    private AuthClient authClient;

    @MockitoBean
    private CourseClient courseClient;

    private final HttpClient httpClient =
            HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(5))
                    .build();

    private String studentToken;

    private String adminToken;

    // ==========================================
    // TEST SETUP
    // ==========================================

    @BeforeEach
    void setUp() throws Exception {

        enrollmentRepository.deleteAllInBatch();

        studentToken = createToken("5", "STUDENT");

        adminToken = createToken("1", "ADMIN");
    }

    @AfterEach
    void cleanUp() {

        enrollmentRepository.deleteAllInBatch();
    }

    // ==========================================
    // TEST 01 - SUCCESSFUL ENROLLMENT
    // ==========================================

    @Test
    void shouldEnrollStudentSuccessfully()
            throws Exception {

        mockStudentProfile();

        mockSuccessfulReservation();

        HttpResponse<String> response =
                enrollStudent();

        assertEquals(200, response.statusCode());

        Enrollment enrollment = findEnrollment();

        assertEquals(
                EnrollmentStatus.ENROLLED,
                enrollment.getStatus()
        );

        assertEquals(
                STUDENT_ID,
                enrollment.getStudentId()
        );

        assertEquals(
                COURSE_ID,
                enrollment.getCourseId()
        );

        assertNotNull(enrollment.getEnrolledAt());

        assertNotNull(enrollment.getReservationId());

        assertEquals(1L, enrollmentRepository.count());

        verify(courseClient).reserveSeat(
                COURSE_ID,
                enrollment.getReservationId(),
                INTERNAL_KEY
        );
    }

    // ==========================================
    // TEST 02 - DUPLICATE ENROLLMENT
    // ==========================================

    @Test
    void shouldPreventDuplicateEnrollment()
            throws Exception {

        mockStudentProfile();

        mockSuccessfulReservation();

        assertEquals(
                200,
                enrollStudent().statusCode()
        );

        UUID reservationId =
                findEnrollment().getReservationId();

        assertEquals(
                200,
                enrollStudent().statusCode()
        );

        assertEquals(
                1L,
                enrollmentRepository.count()
        );

        assertEquals(
                reservationId,
                findEnrollment().getReservationId()
        );

        verify(courseClient, times(1))
                .reserveSeat(
                        COURSE_ID,
                        reservationId,
                        INTERNAL_KEY
                );
    }

    // ==========================================
    // TEST 03 - ADMIN ENROLLMENT
    // ==========================================

    @Test
    void shouldAllowAdminToEnrollStudent()
            throws Exception {

        when(authClient.getStudentById(
                STUDENT_ID,
                "Bearer " + adminToken
        )).thenReturn(studentProfile());

        mockSuccessfulReservation();

        HttpResponse<String> response =
                sendRequest(
                        "POST",
                        BASE_PATH,
                        """
                        {
                            "studentId": 100,
                            "courseId": 10
                        }
                        """,
                        adminToken
                );

        assertEquals(200, response.statusCode());

        assertEquals(
                EnrollmentStatus.ENROLLED,
                findEnrollment().getStatus()
        );
    }

    // ==========================================
    // TEST 04 - MISSING JWT
    // ==========================================

    @Test
    void shouldRejectRequestWithoutToken()
            throws Exception {

        HttpResponse<String> response =
                sendRequest(
                        "POST",
                        BASE_PATH,
                        """
                        {"courseId": 10}
                        """,
                        null
                );

        assertEquals(401, response.statusCode());

        assertEquals(0L, enrollmentRepository.count());

        verifyNoInteractions(authClient, courseClient);
    }

    // ==========================================
    // TEST 05 - STUDENT OWNERSHIP
    // ==========================================

    @Test
    void shouldRejectEnrollmentForAnotherStudent()
            throws Exception {

        mockStudentProfile();

        HttpResponse<String> response =
                sendRequest(
                        "POST",
                        BASE_PATH,
                        """
                        {
                            "studentId": 999,
                            "courseId": 10
                        }
                        """,
                        studentToken
                );

        assertEquals(403, response.statusCode());

        assertEquals(0L, enrollmentRepository.count());

        verifyNoInteractions(courseClient);
    }

    // ==========================================
    // TEST 06 - VALIDATION
    // ==========================================

    @Test
    void shouldRejectInvalidCourseId()
            throws Exception {

        HttpResponse<String> response =
                sendRequest(
                        "POST",
                        BASE_PATH,
                        """
                        {"courseId": -1}
                        """,
                        studentToken
                );

        assertEquals(400, response.statusCode());

        assertTrue(
                response.body().contains("courseId")
        );

        assertEquals(0L, enrollmentRepository.count());

        verifyNoInteractions(authClient, courseClient);
    }

    // ==========================================
    // TEST 07 - FULL COURSE
    // ==========================================

    @Test
    void shouldHandleFullCourse()
            throws Exception {

        mockStudentProfile();

        FeignException failure =
                mockFeignException(409);

        when(courseClient.reserveSeat(
                eq(COURSE_ID),
                any(UUID.class),
                eq(INTERNAL_KEY)
        )).thenThrow(failure);

        assertEquals(
                409,
                enrollStudent().statusCode()
        );

        Enrollment enrollment = findEnrollment();

        assertEquals(
                EnrollmentStatus.PENDING,
                enrollment.getStatus()
        );

        assertNull(enrollment.getEnrolledAt());
    }

    // ==========================================
    // TEST 08 - RETRY AFTER TIMEOUT
    // ==========================================

    @Test
    void shouldPreserveReservationIdAfterTimeout()
            throws Exception {

        mockStudentProfile();

        FeignException timeout =
                mockFeignException(-1);

        when(courseClient.reserveSeat(
                eq(COURSE_ID),
                any(UUID.class),
                eq(INTERNAL_KEY)
        ))
                .thenThrow(timeout)
                .thenReturn(availableCourse());

        assertEquals(
                503,
                enrollStudent().statusCode()
        );

        Enrollment pending = findEnrollment();

        assertEquals(
                EnrollmentStatus.PENDING,
                pending.getStatus()
        );

        UUID originalReservationId =
                pending.getReservationId();

        assertEquals(
                200,
                enrollStudent().statusCode()
        );

        Enrollment confirmed = findEnrollment();

        assertEquals(
                EnrollmentStatus.ENROLLED,
                confirmed.getStatus()
        );

        assertEquals(
                originalReservationId,
                confirmed.getReservationId()
        );

        assertNotNull(confirmed.getEnrolledAt());

        assertEquals(1L, enrollmentRepository.count());

        verify(courseClient, times(2))
                .reserveSeat(
                        COURSE_ID,
                        originalReservationId,
                        INTERNAL_KEY
                );
    }

    // ==========================================
    // TEST 09 - SUCCESSFUL WITHDRAWAL
    // ==========================================

    @Test
    void shouldWithdrawStudentSuccessfully()
            throws Exception {

        mockStudentProfile();

        mockSuccessfulReservation();

        assertEquals(
                200,
                enrollStudent().statusCode()
        );

        UUID reservationId =
                findEnrollment().getReservationId();

        when(courseClient.releaseSeat(
                COURSE_ID,
                reservationId,
                INTERNAL_KEY
        )).thenReturn(releasedCourse());

        assertEquals(
                204,
                withdrawStudent().statusCode()
        );

        assertEquals(
                0L,
                enrollmentRepository.count()
        );

        verify(courseClient).releaseSeat(
                COURSE_ID,
                reservationId,
                INTERNAL_KEY
        );
    }

    // ==========================================
    // TEST 10 - RETRY FAILED WITHDRAWAL
    // ==========================================

    @Test
    void shouldResumeWithdrawalAfterFailure()
            throws Exception {

        mockStudentProfile();

        mockSuccessfulReservation();

        assertEquals(
                200,
                enrollStudent().statusCode()
        );

        UUID reservationId =
                findEnrollment().getReservationId();

        FeignException timeout =
                mockFeignException(-1);

        when(courseClient.releaseSeat(
                COURSE_ID,
                reservationId,
                INTERNAL_KEY
        ))
                .thenThrow(timeout)
                .thenReturn(releasedCourse());

        assertEquals(
                503,
                withdrawStudent().statusCode()
        );

        Enrollment enrollment = findEnrollment();

        assertEquals(
                EnrollmentStatus.WITHDRAWING,
                enrollment.getStatus()
        );

        assertEquals(
                reservationId,
                enrollment.getReservationId()
        );

        assertEquals(
                204,
                withdrawStudent().statusCode()
        );

        assertEquals(
                0L,
                enrollmentRepository.count()
        );

        verify(courseClient, times(2))
                .releaseSeat(
                        COURSE_ID,
                        reservationId,
                        INTERNAL_KEY
                );
    }

    // ==========================================
    // TEST 11 - STUDENT READ OWN ENROLLMENTS
    // ==========================================

    @Test
    void shouldReturnOwnEnrollments()
            throws Exception {

        mockStudentProfile();

        mockSuccessfulReservation();

        assertEquals(
                200,
                enrollStudent().statusCode()
        );

        HttpResponse<String> response =
                sendRequest(
                        "GET",
                        BASE_PATH + "/me",
                        null,
                        studentToken
                );

        assertEquals(200, response.statusCode());

        assertTrue(
                response.body().contains("ENROLLED")
        );

        assertTrue(
                response.body().contains("\"studentId\":100")
        );
    }

    // ==========================================
    // TEST 12 - STUDENT CANNOT READ ALL
    // ==========================================

    @Test
    void shouldRejectStudentReadingAllEnrollments()
            throws Exception {

        HttpResponse<String> response =
                sendRequest(
                        "GET",
                        BASE_PATH,
                        null,
                        studentToken
                );

        assertEquals(403, response.statusCode());

        verifyNoInteractions(authClient, courseClient);
    }

    // ==========================================
    // TEST 13 - ADMIN READ ALL ENROLLMENTS
    // ==========================================

    @Test
    void shouldAllowAdminToReadAllEnrollments()
            throws Exception {

        mockStudentProfile();

        mockSuccessfulReservation();

        assertEquals(
                200,
                enrollStudent().statusCode()
        );

        HttpResponse<String> response =
                sendRequest(
                        "GET",
                        BASE_PATH,
                        null,
                        adminToken
                );

        assertEquals(200, response.statusCode());

        assertTrue(
                response.body().contains("ENROLLED")
        );
    }

    // ==========================================
    // TEST 14 - READ ANOTHER STUDENT ENROLLMENT
    // ==========================================

    @Test
    void shouldRejectReadingAnotherStudentEnrollment()
            throws Exception {

        mockStudentProfile();

        Enrollment anotherEnrollment =
                new Enrollment(999L, COURSE_ID);

        anotherEnrollment.confirmEnrollment();

        anotherEnrollment =
                enrollmentRepository.saveAndFlush(
                        anotherEnrollment
                );

        HttpResponse<String> response =
                sendRequest(
                        "GET",
                        BASE_PATH + "/"
                                + anotherEnrollment.getId(),
                        null,
                        studentToken
                );

        assertEquals(403, response.statusCode());
    }

    // ==========================================
    // TEST 15 - INVALID JWT
    // ==========================================

    @Test
    void shouldRejectInvalidToken()
            throws Exception {

        HttpResponse<String> response =
                sendRequest(
                        "POST",
                        BASE_PATH,
                        """
                        {"courseId": 10}
                        """,
                        "invalid-token"
                );

        assertEquals(401, response.statusCode());

        assertEquals(0L, enrollmentRepository.count());

        verifyNoInteractions(authClient, courseClient);
    }

    // ==========================================
    // TEST 16 - AUTH SERVICE FAILURE
    // ==========================================

    @Test
    void shouldHandleUnavailableAuthService()
            throws Exception {

        FeignException failure =
                mockFeignException(503);

        when(authClient.getMyProfile(
                "Bearer " + studentToken
        )).thenThrow(failure);

        assertEquals(
                503,
                enrollStudent().statusCode()
        );

        assertEquals(0L, enrollmentRepository.count());

        verifyNoInteractions(courseClient);
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================

    private StudentProfileResponse studentProfile() {

        return new StudentProfileResponse(
                STUDENT_ID,
                5L,
                "ST100",
                "Integration Student",
                "Computer Science",
                3
        );
    }

    private void mockStudentProfile() {

        when(authClient.getMyProfile(
                "Bearer " + studentToken
        )).thenReturn(studentProfile());
    }

    private void mockSuccessfulReservation() {

        when(courseClient.reserveSeat(
                eq(COURSE_ID),
                any(UUID.class),
                eq(INTERNAL_KEY)
        )).thenReturn(availableCourse());
    }

    private CourseAvailabilityResponse availableCourse() {

        return new CourseAvailabilityResponse(
                COURSE_ID,
                "CS101",
                30,
                1,
                29,
                true
        );
    }

    private CourseAvailabilityResponse releasedCourse() {

        return new CourseAvailabilityResponse(
                COURSE_ID,
                "CS101",
                30,
                0,
                30,
                true
        );
    }

    private FeignException mockFeignException(int status) {

        FeignException exception =
                mock(FeignException.class);

        when(exception.status()).thenReturn(status);

        return exception;
    }

    private Enrollment findEnrollment() {

        return enrollmentRepository
                .findByStudentIdAndCourseId(
                        STUDENT_ID,
                        COURSE_ID
                )
                .orElseThrow();
    }

    private HttpResponse<String> enrollStudent()
            throws Exception {

        return sendRequest(
                "POST",
                BASE_PATH,
                """
                {"courseId": 10}
                """,
                studentToken
        );
    }

    private HttpResponse<String> withdrawStudent()
            throws Exception {

        return sendRequest(
                "DELETE",
                BASE_PATH + "/withdraw?courseId=10",
                null,
                studentToken
        );
    }

    private HttpResponse<String> sendRequest(
            String method,
            String path,
            String body,
            String token
    ) throws Exception {

        HttpRequest.Builder builder =
                HttpRequest.newBuilder()
                        .uri(
                                URI.create(
                                        "http://localhost:"
                                                + port
                                                + path
                                )
                        )
                        .timeout(Duration.ofSeconds(15));

        if (token != null) {

            builder.header(
                    "Authorization",
                    "Bearer " + token
            );
        }

        if (body != null) {

            builder.header(
                    "Content-Type",
                    "application/json"
            );

            builder.method(
                    method,
                    HttpRequest.BodyPublishers.ofString(body)
            );

        } else {

            builder.method(
                    method,
                    HttpRequest.BodyPublishers.noBody()
            );
        }

        return httpClient.send(
                builder.build(),
                HttpResponse.BodyHandlers.ofString()
        );
    }

    // ==========================================
    // JWT GENERATION
    // ==========================================

    private String createToken(
            String subject,
            String role
    ) throws Exception {

        long now =
                Instant.now().getEpochSecond();

        String header = """
                {"alg":"HS256","typ":"JWT"}
                """;

        String payload = """
                {
                    "sub":"%s",
                    "iss":"auth-service",
                    "role":"%s",
                    "email":"test@example.com",
                    "iat":%d,
                    "exp":%d
                }
                """.formatted(
                        subject,
                        role,
                        now,
                        now + 300
                );

        String unsignedToken =
                base64Url(
                        header.getBytes(StandardCharsets.UTF_8)
                )
                + "."
                + base64Url(
                        payload.getBytes(StandardCharsets.UTF_8)
                );

        byte[] key =
                Base64.getDecoder().decode(jwtSecret);

        Mac mac = Mac.getInstance("HmacSHA256");

        mac.init(
                new SecretKeySpec(key, "HmacSHA256")
        );

        byte[] signature =
                mac.doFinal(
                        unsignedToken.getBytes(
                                StandardCharsets.UTF_8
                        )
                );

        return unsignedToken
                + "."
                + base64Url(signature);
    }

    private String base64Url(byte[] value) {

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(value);
    }
}
