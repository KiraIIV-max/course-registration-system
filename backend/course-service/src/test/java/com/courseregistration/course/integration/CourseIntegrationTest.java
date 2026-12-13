package com.courseregistration.course.integration;

import com.courseregistration.course.entity.Course;
import com.courseregistration.course.repository.CourseRepository;
import com.courseregistration.course.service.CourseService;
import com.courseregistration.course.exception.CourseCapacityException;

import org.junit.jupiter.api.Test;
import com.courseregistration.course.service.CourseDependencies;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import java.time.Duration;
import java.time.Instant;

import java.security.SecureRandom;

import java.util.Base64;
import java.util.UUID;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import javax.crypto.spec.SecretKeySpec;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment =
                SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("test")
class CourseIntegrationTest {

    @MockitoBean
    private CourseDependencies dependencies;

    @LocalServerPort
    private int port;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CourseService courseService;

    @Autowired
    private ObjectMapper objectMapper;

    private final HttpClient httpClient =
            HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();

    private static final String TEST_SECRET =
            generateTestSecret();

    @DynamicPropertySource
    static void configureProperties(
            DynamicPropertyRegistry registry
    ) {

        registry.add(
                "jwt.secret",
                () -> TEST_SECRET
        );

        registry.add(
                "spring.datasource.url",
                () -> "jdbc:postgresql://localhost:5432/course_test_db"
        );

        registry.add(
                "spring.jpa.hibernate.ddl-auto",
                () -> "create-drop"
        );
    }

    // ==========================================
    // HEALTH CHECK
    // ==========================================

    @Test
    void applicationHealthShouldBeUp()
            throws Exception {

        HttpResponse<String> response =
                sendRequest(
                        "GET",
                        "/actuator/health",
                        null,
                        null
                );

        assertEquals(200, response.statusCode());

        assertTrue(response.body().contains("\"UP\""));
    }

    // ==========================================
    // AUTHENTICATION TESTS
    // ==========================================

    @Test
    void missingTokenShouldReturnUnauthorized()
            throws Exception {

        HttpResponse<String> response =
                sendRequest(
                        "GET",
                        "/api/courses",
                        null,
                        null
                );

        assertEquals(401, response.statusCode());
    }

    @Test
    void invalidTokenShouldReturnUnauthorized()
            throws Exception {

        HttpResponse<String> response =
                sendRequest(
                        "GET",
                        "/api/courses",
                        "invalid-token",
                        null
                );

        assertEquals(401, response.statusCode());
    }

    // ==========================================
    // CREATE COURSE
    // ==========================================

    @Test
    void adminShouldCreateCourse()
            throws Exception {

        String courseCode = randomCourseCode();

        HttpResponse<String> response =
                sendRequest(
                        "POST",
                        "/api/courses",
                        generateToken("ADMIN"),
                        courseJson(courseCode, 50)
                );

        assertEquals(201, response.statusCode());

        var body =
                objectMapper.readTree(response.body());

        assertEquals(
                courseCode,
                body.get("courseCode").asText()
        );

        assertEquals(
                0,
                body.get("seatsTaken").asInt()
        );

        assertEquals(
                50,
                body.get("availableSeats").asInt()
        );

        assertTrue(
                courseRepository.existsByCourseCode(
                        courseCode
                )
        );
    }

    @Test
    void studentShouldNotCreateCourse()
            throws Exception {

        String courseCode = randomCourseCode();

        HttpResponse<String> response =
                sendRequest(
                        "POST",
                        "/api/courses",
                        generateToken("STUDENT"),
                        courseJson(courseCode, 50)
                );

        assertEquals(403, response.statusCode());

        assertFalse(
                courseRepository.existsByCourseCode(
                        courseCode
                )
        );
    }

    // ==========================================
    // RETRIEVE COURSES
    // ==========================================

    @Test
    void studentShouldViewCourses()
            throws Exception {

        Course course = createTestCourse(50);

        HttpResponse<String> response =
                sendRequest(
                        "GET",
                        "/api/courses",
                        generateToken("STUDENT"),
                        null
                );

        assertEquals(200, response.statusCode());

        assertTrue(
                response.body().contains(
                        course.getCourseCode()
                )
        );
    }

    // ==========================================
    // UPDATE COURSE
    // ==========================================

    @Test
    void adminShouldUpdateCourse()
            throws Exception {

        Course course = createTestCourse(50);

        HttpResponse<String> response =
                sendRequest(
                        "PUT",
                        "/api/courses/" + course.getId(),
                        generateToken("ADMIN"),
                        courseJson(
                                course.getCourseCode(),
                                70
                        )
                );

        assertEquals(200, response.statusCode());

        assertEquals(
                70,
                objectMapper.readTree(response.body())
                        .get("capacity")
                        .asInt()
        );

        Course updatedCourse =
                courseRepository.findById(course.getId())
                        .orElseThrow();

        assertEquals(70, updatedCourse.getCapacity());
    }

    // ==========================================
    // DELETE COURSE
    // ==========================================

    @Test
    void adminShouldDeleteCourse()
            throws Exception {

        Course course = createTestCourse(50);

        HttpResponse<String> response =
                sendRequest(
                        "DELETE",
                        "/api/courses/" + course.getId(),
                        generateToken("ADMIN"),
                        null
                );

        assertEquals(204, response.statusCode());

        Course archived = courseRepository
                .findById(course.getId())
                .orElseThrow();

        assertTrue(archived.isArchived());
        assertFalse(archived.isAvailable());

        verify(dependencies)
                .requireNoEnrollments(course.getId());

        HttpResponse<String> catalog = sendRequest(
                "GET",
                "/api/courses",
                generateToken("STUDENT"),
                null
        );

        assertEquals(200, catalog.statusCode());

        var courses = objectMapper.readTree(catalog.body());

        for (var item : courses) {
            assertNotEquals(
                    course.getId().longValue(),
                    item.get("id").asLong()
            );
        }

        HttpResponse<String> historical = sendRequest(
                "GET",
                "/api/courses/" + course.getId(),
                generateToken("ADMIN"),
                null
        );

        assertEquals(200, historical.statusCode());
    }

    // ==========================================

    @Test
    void shouldRejectArchivingWithExistingEnrollments()
            throws Exception {

        Course course = createTestCourse(50);

        doThrow(new CourseCapacityException(
                "Course still has enrollment records or requests"
        )).when(dependencies)
                .requireNoEnrollments(course.getId());

        HttpResponse<String> response = sendRequest(
                "DELETE",
                "/api/courses/" + course.getId(),
                generateToken("ADMIN"),
                null
        );

        assertEquals(409, response.statusCode());

        assertFalse(courseRepository
                .findById(course.getId())
                .orElseThrow()
                .isArchived());
    }

    @Test
    void shouldFailClosedWhenDependencyUnavailable()
            throws Exception {

        Course course = createTestCourse(50);

        doThrow(new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Cannot verify course dependencies"
        )).when(dependencies)
                .requireNoEnrollments(course.getId());

        HttpResponse<String> response = sendRequest(
                "DELETE",
                "/api/courses/" + course.getId(),
                generateToken("ADMIN"),
                null
        );

        assertEquals(503, response.statusCode());

        assertFalse(courseRepository
                .findById(course.getId())
                .orElseThrow()
                .isArchived());
    }

    // DUPLICATE COURSE CODE
    // ==========================================

    @Test
    void duplicateCourseCodeShouldReturnConflict()
            throws Exception {

        Course course = createTestCourse(50);

        HttpResponse<String> response =
                sendRequest(
                        "POST",
                        "/api/courses",
                        generateToken("ADMIN"),
                        courseJson(
                                course.getCourseCode(),
                                50
                        )
                );

        assertEquals(409, response.statusCode());
    }

    // ==========================================
    // VALIDATION
    // ==========================================

    @Test
    void invalidCapacityShouldReturnBadRequest()
            throws Exception {

        HttpResponse<String> response =
                sendRequest(
                        "POST",
                        "/api/courses",
                        generateToken("ADMIN"),
                        courseJson(
                                randomCourseCode(),
                                0
                        )
                );

        assertEquals(400, response.statusCode());
    }

    // ==========================================
    // RESOURCE NOT FOUND
    // ==========================================

    @Test
    void missingCourseShouldReturnNotFound()
            throws Exception {

        HttpResponse<String> response =
                sendRequest(
                        "GET",
                        "/api/courses/" + Long.MAX_VALUE,
                        generateToken("STUDENT"),
                        null
                );

        assertEquals(404, response.statusCode());
    }

    // ==========================================
    // CONCURRENT SEAT RESERVATION
    // ==========================================

    @Test
    void concurrentReservationsShouldPreventOverbooking()
            throws Exception {

        Course course = createTestCourse(1);

        Long courseId = course.getId();

        CountDownLatch ready = new CountDownLatch(2);

        CountDownLatch start = new CountDownLatch(1);

        var executor = Executors.newFixedThreadPool(2);

        try {

            var first = executor.submit(() -> {

                ready.countDown();

                if (!start.await(10, TimeUnit.SECONDS)) {
                    throw new IllegalStateException(
                            "Start timeout"
                    );
                }

                return tryReserveSeat(courseId);
            });

            var second = executor.submit(() -> {

                ready.countDown();

                if (!start.await(10, TimeUnit.SECONDS)) {
                    throw new IllegalStateException(
                            "Start timeout"
                    );
                }

                return tryReserveSeat(courseId);
            });

            assertTrue(
                    ready.await(10, TimeUnit.SECONDS)
            );

            start.countDown();

            boolean firstResult =
                    first.get(30, TimeUnit.SECONDS);

            boolean secondResult =
                    second.get(30, TimeUnit.SECONDS);

            int successfulReservations =
                    (firstResult ? 1 : 0)
                            + (secondResult ? 1 : 0);

            assertEquals(
                    1,
                    successfulReservations
            );

            Course updatedCourse =
                    courseRepository.findById(courseId)
                            .orElseThrow();

            assertEquals(
                    1,
                    updatedCourse.getSeatsTaken()
            );

            assertEquals(
                    0,
                    updatedCourse.getAvailableSeats()
            );

        } finally {

            start.countDown();

            executor.shutdownNow();
        }
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================

    private boolean tryReserveSeat(Long courseId) {

        try {

            courseService.reserveSeat(courseId);

            return true;

        } catch (CourseCapacityException ex) {

            return false;
        }
    }

    private Course createTestCourse(int capacity) {

        Course course = new Course(
                randomCourseCode(),
                "Integration Test Course",
                "Integration testing",
                3,
                capacity,
                "Test Instructor",
                "Fall 2026"
        );

        return courseRepository.saveAndFlush(course);
    }

    private static String randomCourseCode() {

        return "TST-"
                + UUID.randomUUID()
                .toString()
                .substring(0, 12)
                .toUpperCase();
    }

    private static String courseJson(
            String courseCode,
            int capacity
    ) {

        return """
                {
                    "courseCode": "%s",
                    "title": "Integration Test Course",
                    "description": "Testing Course API",
                    "creditHours": 3,
                    "capacity": %d,
                    "instructorName": "Test Instructor",
                    "semester": "Fall 2026"
                }
                """.formatted(courseCode, capacity);
    }

    private static String generateTestSecret() {

        byte[] bytes = new byte[32];

        new SecureRandom().nextBytes(bytes);

        return Base64.getEncoder()
                .encodeToString(bytes);
    }

    private String generateToken(String role) {

        byte[] keyBytes =
                Base64.getDecoder().decode(TEST_SECRET);

        var secretKey = new SecretKeySpec(
                keyBytes,
                "HmacSHA256"
        );

        JwtEncoder encoder =
                new NimbusJwtEncoder(
                        new ImmutableSecret<>(secretKey)
                );

        Instant now = Instant.now();

        JwtClaimsSet claims =
                JwtClaimsSet.builder()
                        .issuer("auth-service")
                        .subject("1")
                        .issuedAt(now)
                        .expiresAt(now.plusSeconds(3600))
                        .claim("email", "test@example.com")
                        .claim("role", role)
                        .build();

        JwsHeader header =
                JwsHeader.with(MacAlgorithm.HS256)
                        .build();

        return encoder.encode(
                JwtEncoderParameters.from(
                        header,
                        claims
                )
        ).getTokenValue();
    }

    private HttpResponse<String> sendRequest(
            String method,
            String path,
            String token,
            String body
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
                        .timeout(Duration.ofSeconds(30));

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