package com.courseregistration.course.integration;

import com.courseregistration.course.entity.Course;
import com.courseregistration.course.repository.CourseRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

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

import javax.crypto.spec.SecretKeySpec;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

import java.time.Duration;
import java.time.Instant;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment =
                SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("test")
class CourseSearchIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private final HttpClient httpClient =
            HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();

    private static final String TEST_SECRET =
            generateTestSecret();

    private final List<Long> createdCourseIds =
            new ArrayList<>();

    private String marker;

    private Course softwareCourse;
    private Course databaseCourse;
    private Course networkCourse;

    // ==========================================
    // TEST CONFIGURATION
    // ==========================================

    @DynamicPropertySource
    static void configureProperties(
            DynamicPropertyRegistry registry) {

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
    // TEST DATA
    // ==========================================

    @BeforeEach
    void setUp() {

        marker = UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase(Locale.ROOT);

        softwareCourse = createCourse(
                "SE-" + marker,
                marker + " Software Engineering",
                3,
                50,
                10,
                "Ahmed Hassan",
                "Fall 2026"
        );

        databaseCourse = createCourse(
                "DB-" + marker,
                marker + " Database Systems",
                4,
                30,
                30,
                "Mohamed Ali",
                "Fall 2026"
        );

        networkCourse = createCourse(
                "NW-" + marker,
                marker + " Computer Networks",
                3,
                40,
                5,
                "Ahmed Hassan",
                "Spring 2027"
        );
    }

    @AfterEach
    void cleanUp() {

        if (!createdCourseIds.isEmpty()) {

            courseRepository.deleteAllById(
                    createdCourseIds
            );

            courseRepository.flush();

            createdCourseIds.clear();
        }
    }

    // ==========================================
    // 1. SEARCH BY COURSE TITLE
    // ==========================================

    @Test
    void shouldSearchByCourseTitle()
            throws Exception {

        HttpResponse<String> response = search(
                "keyword=" + encode(
                        marker + " Software"
                )
        );

        assertCourses(
                response,
                softwareCourse.getCourseCode()
        );
    }

    // ==========================================
    // 2. SEARCH BY COURSE CODE
    // ==========================================

    @Test
    void shouldSearchByCourseCode()
            throws Exception {

        HttpResponse<String> response = search(
                "keyword=" + encode(
                        databaseCourse.getCourseCode()
                )
        );

        assertCourses(
                response,
                databaseCourse.getCourseCode()
        );
    }

    // ==========================================
    // 3. CASE-INSENSITIVE SEARCH
    // ==========================================

    @Test
    void shouldIgnoreKeywordLetterCase()
            throws Exception {

        HttpResponse<String> response = search(
                "keyword=" + encode(
                        marker.toLowerCase(Locale.ROOT)
                                + " sOfTwArE"
                )
        );

        assertCourses(
                response,
                softwareCourse.getCourseCode()
        );
    }

    // ==========================================
    // 4. FILTER BY SEMESTER
    // ==========================================

    @Test
    void shouldFilterBySemester()
            throws Exception {

        HttpResponse<String> response = search(
                "keyword=" + encode(marker)
                        + "&semester="
                        + encode("fall 2026")
        );

        assertCourses(
                response,
                softwareCourse.getCourseCode(),
                databaseCourse.getCourseCode()
        );
    }

    // ==========================================
    // 5. FILTER AVAILABLE COURSES
    // ==========================================

    @Test
    void shouldReturnAvailableCourses()
            throws Exception {

        HttpResponse<String> response = search(
                "keyword=" + encode(marker)
                        + "&available=true"
        );

        assertCourses(
                response,
                softwareCourse.getCourseCode(),
                networkCourse.getCourseCode()
        );
    }

    // ==========================================
    // 6. FILTER FULL COURSES
    // ==========================================

    @Test
    void shouldReturnFullCourses()
            throws Exception {

        HttpResponse<String> response = search(
                "keyword=" + encode(marker)
                        + "&available=false"
        );

        assertCourses(
                response,
                databaseCourse.getCourseCode()
        );
    }

    // ==========================================
    // 7. FILTER BY CREDIT HOURS
    // ==========================================

    @Test
    void shouldFilterByCreditHours()
            throws Exception {

        HttpResponse<String> response = search(
                "keyword=" + encode(marker)
                        + "&creditHours=3"
        );

        assertCourses(
                response,
                softwareCourse.getCourseCode(),
                networkCourse.getCourseCode()
        );
    }

    // ==========================================
    // 8. SEARCH BY INSTRUCTOR
    // ==========================================

    @Test
    void shouldSearchByInstructorName()
            throws Exception {

        HttpResponse<String> response = search(
                "keyword=" + encode(marker)
                        + "&instructorName="
                        + encode("ahmed")
        );

        assertCourses(
                response,
                softwareCourse.getCourseCode(),
                networkCourse.getCourseCode()
        );
    }

    // ==========================================
    // 9. COMBINE MULTIPLE FILTERS
    // ==========================================

    @Test
    void shouldCombineMultipleFilters()
            throws Exception {

        HttpResponse<String> response = search(
                "keyword=" + encode(marker)
                        + "&semester="
                        + encode("Fall 2026")
                        + "&available=true"
                        + "&creditHours=3"
                        + "&instructorName="
                        + encode("Ahmed")
        );

        assertCourses(
                response,
                softwareCourse.getCourseCode()
        );
    }

    // ==========================================
    // 10. EMPTY SEARCH RESULTS
    // ==========================================

    @Test
    void shouldReturnEmptyListWhenNoCourseMatches()
            throws Exception {

        HttpResponse<String> response = search(
                "keyword=" + encode(
                        "NONEXISTENT-" + UUID.randomUUID()
                )
        );

        assertCourses(response);
    }

    // ==========================================
    // 11. INVALID CREDIT HOURS
    // ==========================================

    @Test
    void shouldRejectInvalidCreditHours()
            throws Exception {

        HttpResponse<String> response = search(
                "creditHours=0"
        );

        assertEquals(
                400,
                response.statusCode(),
                response.body()
        );
    }

    // ==========================================
    // 12. SEARCH WITHOUT JWT
    // ==========================================

    @Test
    void shouldRejectSearchWithoutToken()
            throws Exception {

        HttpResponse<String> response = sendGet(
                "/api/courses?keyword=Software",
                null
        );

        assertEquals(
                401,
                response.statusCode(),
                response.body()
        );
    }

    // ==========================================
    // CREATE TEST COURSE
    // ==========================================

    private Course createCourse(
            String courseCode,
            String title,
            int creditHours,
            int capacity,
            int seatsTaken,
            String instructorName,
            String semester) {

        Course course = new Course(
                courseCode,
                title,
                "Search integration testing",
                creditHours,
                capacity,
                instructorName,
                semester
        );

        course.setSeatsTaken(seatsTaken);

        Course savedCourse =
                courseRepository.saveAndFlush(course);

        createdCourseIds.add(
                savedCourse.getId()
        );

        return savedCourse;
    }

    // ==========================================
    // ASSERT SEARCH RESULTS
    // ==========================================

    private void assertCourses(
            HttpResponse<String> response,
            String... expectedCodes)
            throws Exception {

        assertEquals(
                200,
                response.statusCode(),
                response.body()
        );

        var body =
                objectMapper.readTree(response.body());

        assertTrue(body.isArray());

        assertEquals(
                expectedCodes.length,
                body.size(),
                response.body()
        );

        List<String> actualCodes =
                new ArrayList<>();

        for (var item : body) {

            actualCodes.add(
                    item.get("courseCode").asText()
            );
        }

        assertTrue(
                actualCodes.containsAll(
                        List.of(expectedCodes)
                ),
                "Unexpected courses: " + actualCodes
        );
    }

    // ==========================================
    // HTTP REQUEST HELPERS
    // ==========================================

    private HttpResponse<String> search(
            String query)
            throws Exception {

        return sendGet(
                "/api/courses?" + query,
                generateToken("STUDENT")
        );
    }

    private HttpResponse<String> sendGet(
            String path,
            String token)
            throws Exception {

        HttpRequest.Builder builder =
                HttpRequest.newBuilder()
                        .uri(URI.create(
                                "http://localhost:"
                                        + port
                                        + path
                        ))
                        .timeout(Duration.ofSeconds(30))
                        .GET();

        if (token != null) {

            builder.header(
                    "Authorization",
                    "Bearer " + token
            );
        }

        return httpClient.send(
                builder.build(),
                HttpResponse.BodyHandlers.ofString()
        );
    }

    private static String encode(String value) {

        return URLEncoder.encode(
                value,
                StandardCharsets.UTF_8
        );
    }

    // ==========================================
    // JWT HELPERS
    // ==========================================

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
}