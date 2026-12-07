package com.courseregistration.grade.integration;

import com.courseregistration.grade.client.AuthClient;
import com.courseregistration.grade.client.EnrollmentClient;
import com.courseregistration.grade.dto.EnrollmentResponse;
import com.courseregistration.grade.dto.StudentProfileResponse;
import com.courseregistration.grade.entity.Grade;
import com.courseregistration.grade.repository.GradeRepository;
import com.courseregistration.grade.service.GradeService;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import feign.FeignException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.net.URI;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import java.time.Duration;
import java.time.Instant;

import java.util.Base64;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest(
    webEnvironment =
        SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
class GradeIntegrationTest {

    @LocalServerPort
    private int port;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Autowired
    private GradeRepository gradeRepository;

    @Autowired
    private GradeService gradeService;

    @MockitoBean
    private AuthClient authClient;

    @MockitoBean
    private EnrollmentClient enrollmentClient;

    private final HttpClient httpClient =
        HttpClient.newBuilder()

            .connectTimeout(Duration.ofSeconds(5))

            .build();

    private String adminToken;

    private String studentToken;

    @BeforeEach
    void setUp() throws Exception {

        gradeRepository.deleteAllInBatch();

        adminToken = createToken("ADMIN", "1");

        studentToken = createToken("STUDENT", "5");

        when(enrollmentClient.getEnrollmentById(
            anyLong(),
            anyString()
        )).thenAnswer(invocation ->

            new EnrollmentResponse(
                invocation.getArgument(0),
                100L,
                20L,
                "ENROLLED",
                Instant.now(),
                Instant.now()
            )
        );

        when(authClient.getMyProfile(anyString()))

            .thenReturn(
                new StudentProfileResponse(
                    100L,
                    5L,
                    "ST100",
                    "Test Student",
                    "IS",
                    3
                )
            );
    }

    @AfterEach
    void cleanUp() {

        gradeRepository.deleteAllInBatch();
    }

    // ========================================
    // CREATE GRADE
    // ========================================

    @Test
    void shouldCreateGrade() throws Exception {

        HttpResponse<String> response = request(

            "POST",

            "/api/grades",

            adminToken,

            """
            {
                "enrollmentId": 10,
                "score": 85.50
            }
            """
        );

        assertEquals(
            201,
            response.statusCode(),
            response.body()
        );

        assertEquals(1, gradeRepository.count());

        Grade grade = gradeRepository
            .findByEnrollmentId(10L)
            .orElseThrow();

        assertEquals(100L, grade.getStudentId());

        assertEquals(20L, grade.getCourseId());

        assertEquals(
            0,
            new BigDecimal("85.50")
                .compareTo(grade.getScore())
        );

        assertNotNull(grade.getCreatedAt());

        assertNotNull(grade.getUpdatedAt());
    }

    @Test
    void shouldRejectDuplicateGrade() throws Exception {

        saveGrade(10L, 100L);

        HttpResponse<String> response = request(

            "POST",

            "/api/grades",

            adminToken,

            """
            {
                "enrollmentId": 10,
                "score": 90
            }
            """
        );

        assertEquals(
            409,
            response.statusCode(),
            response.body()
        );

        assertEquals(1, gradeRepository.count());
    }

    @Test
    void shouldRejectInvalidScore() throws Exception {

        HttpResponse<String> response = request(

            "POST",

            "/api/grades",

            adminToken,

            """
            {
                "enrollmentId": 10,
                "score": 101
            }
            """
        );

        assertEquals(400, response.statusCode());

        assertEquals(0, gradeRepository.count());
    }

    @Test
    void shouldRejectMissingScore() throws Exception {

        HttpResponse<String> response = request(

            "POST",

            "/api/grades",

            adminToken,

            """
            {
                "enrollmentId": 10
            }
            """
        );

        assertEquals(400, response.statusCode());
    }

    @Test
    void shouldRejectPendingEnrollment() throws Exception {

        when(enrollmentClient.getEnrollmentById(
            eq(10L),
            anyString()
        )).thenReturn(

            new EnrollmentResponse(
                10L,
                100L,
                20L,
                "PENDING",
                null,
                Instant.now()
            )
        );

        HttpResponse<String> response = request(

            "POST",

            "/api/grades",

            adminToken,

            """
            {
                "enrollmentId": 10,
                "score": 85
            }
            """
        );

        assertEquals(
            409,
            response.statusCode(),
            response.body()
        );

        assertEquals(0, gradeRepository.count());
    }

    @Test
    void shouldRejectMissingEnrollment() throws Exception {

        FeignException exception =
            mock(FeignException.class);

        when(exception.status()).thenReturn(404);

        when(enrollmentClient.getEnrollmentById(
            eq(999L),
            anyString()
        )).thenThrow(exception);

        HttpResponse<String> response = request(

            "POST",

            "/api/grades",

            adminToken,

            """
            {
                "enrollmentId": 999,
                "score": 85
            }
            """
        );

        assertEquals(404, response.statusCode());

        assertEquals(0, gradeRepository.count());
    }

    @Test
    void shouldHandleUnavailableService() throws Exception {

        FeignException exception =
            mock(FeignException.class);

        when(exception.status()).thenReturn(503);

        when(enrollmentClient.getEnrollmentById(
            eq(10L),
            anyString()
        )).thenThrow(exception);

        HttpResponse<String> response = request(

            "POST",

            "/api/grades",

            adminToken,

            """
            {
                "enrollmentId": 10,
                "score": 85
            }
            """
        );

        assertEquals(503, response.statusCode());

        assertEquals(0, gradeRepository.count());
    }

    // ========================================
    // UPDATE AND DELETE
    // ========================================

    @Test
    void shouldUpdateGrade() throws Exception {

        Grade grade = saveGrade(10L, 100L);

        HttpResponse<String> response = request(

            "PUT",

            "/api/grades/" + grade.getId(),

            adminToken,

            """
            {
                "score": 95.50
            }
            """
        );

        assertEquals(
            200,
            response.statusCode(),
            response.body()
        );

        Grade updated = gradeRepository
            .findById(grade.getId())
            .orElseThrow();

        assertEquals(
            0,
            new BigDecimal("95.50")
                .compareTo(updated.getScore())
        );
    }

    @Test
    void shouldDeleteGrade() throws Exception {

        Grade grade = saveGrade(10L, 100L);

        HttpResponse<String> response = request(

            "DELETE",

            "/api/grades/" + grade.getId(),

            adminToken,

            null
        );

        assertEquals(204, response.statusCode());

        assertFalse(
            gradeRepository.existsById(grade.getId())
        );
    }

    @Test
    void shouldReturnNotFound() throws Exception {

        HttpResponse<String> response = request(

            "GET",

            "/api/grades/99999999",

            adminToken,

            null
        );

        assertEquals(404, response.statusCode());
    }

    // ========================================
    // AUTHORIZATION
    // ========================================

    @Test
    void shouldRejectMissingToken() throws Exception {

        HttpResponse<String> response = request(

            "GET",

            "/api/grades",

            null,

            null
        );

        assertEquals(401, response.statusCode());
    }

    @Test
    void shouldRejectInvalidToken() throws Exception {

        HttpResponse<String> response = request(

            "GET",

            "/api/grades",

            "invalid-token",

            null
        );

        assertEquals(401, response.statusCode());
    }

    @Test
    void shouldRejectStudentCreatingGrade() throws Exception {

        HttpResponse<String> response = request(

            "POST",

            "/api/grades",

            studentToken,

            """
            {
                "enrollmentId": 10,
                "score": 85
            }
            """
        );

        assertEquals(403, response.statusCode());

        assertEquals(0, gradeRepository.count());
    }

    @Test
    void shouldRejectStudentListingAllGrades()
            throws Exception {

        HttpResponse<String> response = request(

            "GET",

            "/api/grades",

            studentToken,

            null
        );

        assertEquals(403, response.statusCode());
    }

    @Test
    void shouldReturnStudentOwnGrades() throws Exception {

        saveGrade(10L, 100L);

        saveGrade(11L, 200L);

        HttpResponse<String> response = request(

            "GET",

            "/api/grades/me",

            studentToken,

            null
        );

        assertEquals(
            200,
            response.statusCode(),
            response.body()
        );

        assertTrue(
            response.body().contains("\"studentId\":100")
        );

        assertFalse(
            response.body().contains("\"studentId\":200")
        );
    }

    @Test
    void shouldRejectAnotherStudentsGrade()
            throws Exception {

        Grade grade = saveGrade(10L, 200L);

        HttpResponse<String> response = request(

            "GET",

            "/api/grades/" + grade.getId(),

            studentToken,

            null
        );

        assertEquals(403, response.statusCode());
    }

    @Test
    void shouldAllowAdminListingGrades() throws Exception {

        saveGrade(10L, 100L);

        saveGrade(11L, 200L);

        HttpResponse<String> response = request(

            "GET",

            "/api/grades",

            adminToken,

            null
        );

        assertEquals(200, response.statusCode());

        assertTrue(
            response.body().contains("\"studentId\":100")
        );

        assertTrue(
            response.body().contains("\"studentId\":200")
        );
    }

    @Test
    void shouldReturnGradesByStudent() throws Exception {

        saveGrade(10L, 100L);

        saveGrade(11L, 200L);

        HttpResponse<String> response = request(

            "GET",

            "/api/grades/student/100",

            adminToken,

            null
        );

        assertEquals(200, response.statusCode());

        assertTrue(
            response.body().contains("\"studentId\":100")
        );

        assertFalse(
            response.body().contains("\"studentId\":200")
        );
    }

    @Test
    void shouldReturnGradesByCourse() throws Exception {

        saveGrade(10L, 100L);

        gradeRepository.saveAndFlush(

            new Grade(
                11L,
                100L,
                30L,
                new BigDecimal("90")
            )
        );

        HttpResponse<String> response = request(

            "GET",

            "/api/grades/course/20",

            adminToken,

            null
        );

        assertEquals(200, response.statusCode());

        assertTrue(
            response.body().contains("\"courseId\":20")
        );

        assertFalse(
            response.body().contains("\"courseId\":30")
        );
    }

    // ========================================
    // AOP VERIFICATION
    // ========================================

    @Test
    void shouldExecuteBothAspects(
            CapturedOutput output
    ) throws Exception {

        assertTrue(AopUtils.isAopProxy(gradeService));

        HttpResponse<String> response = request(

            "GET",

            "/api/grades",

            adminToken,

            null
        );

        assertEquals(200, response.statusCode());

        assertTrue(

            output.getAll().contains(
                "[LOGGING AOP] Executing "
                + "GradeService.getAllGrades"
            )
        );

        assertTrue(

            output.getAll().contains(
                "[EXECUTION TIME AOP] "
                + "GradeService.getAllGrades took"
            )
        );
    }

    // ========================================
    // HELPER METHODS
    // ========================================

    private Grade saveGrade(
            Long enrollmentId,
            Long studentId
    ) {

        return gradeRepository.saveAndFlush(

            new Grade(
                enrollmentId,
                studentId,
                20L,
                new BigDecimal("85.00")
            )
        );
    }

    private String createToken(

            String role,

            String subject

    ) throws Exception {

        Instant now = Instant.now();

        JWTClaimsSet claims =
            new JWTClaimsSet.Builder()

                .issuer("auth-service")

                .subject(subject)

                .claim("role", role)

                .claim(
                    "email",
                    "test@university.com"
                )

                .issueTime(Date.from(now))

                .expirationTime(
                    Date.from(now.plusSeconds(3600))
                )

                .build();

        SignedJWT signedJWT = new SignedJWT(

            new JWSHeader(JWSAlgorithm.HS256),

            claims
        );

        signedJWT.sign(

            new MACSigner(

                Base64.getDecoder().decode(jwtSecret)
            )
        );

        return signedJWT.serialize();
    }

    private HttpResponse<String> request(

            String method,

            String path,

            String token,

            String body

    ) throws Exception {

        HttpRequest.Builder builder =
            HttpRequest.newBuilder()

                .uri(
                    URI.create(
                        "http://localhost:" + port + path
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
}
