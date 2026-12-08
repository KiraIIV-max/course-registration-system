package com.courseregistration.auth.integration;

import com.courseregistration.auth.entity.Role;
import com.courseregistration.auth.entity.User;
import com.courseregistration.auth.repository.UserRepository;
import com.courseregistration.auth.repository.StudentProfileRepository;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("test")
class AuthIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final HttpClient httpClient =
            HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();

    // =========================
    // Test Configuration
    // =========================

    @DynamicPropertySource
    static void testProperties(
            DynamicPropertyRegistry registry) {

        byte[] key = new byte[32];

        new SecureRandom().nextBytes(key);

        String secret =
                Base64.getEncoder().encodeToString(key);

        registry.add("jwt.secret", () -> secret);

        registry.add(
                "spring.datasource.url",
                () -> "jdbc:postgresql://localhost:5432/auth_test_db"
        );

        registry.add(
                "admin.bootstrap.enabled",
                () -> false
        );
    }

    // =========================
    // Test 1: Successful Registration
    // =========================

    @Test
    void register_ShouldCreateUserAndProfile()
            throws Exception {

        String email = uniqueEmail();
        String studentNumber = uniqueStudentNumber();

        var response = registerStudent(
                email,
                studentNumber
        );

        assertEquals(201, response.statusCode());

        JsonNode body =
                objectMapper.readTree(response.body());

        assertFalse(
                body.path("accessToken").asText().isBlank()
        );

        assertEquals(
                "STUDENT",
                body.path("user").path("role").asText()
        );

        User user = userRepository
                .findByEmail(email)
                .orElseThrow();

        assertNotEquals(
                "Student@123",
                user.getPasswordHash()
        );

        assertTrue(
                passwordEncoder.matches(
                        "Student@123",
                        user.getPasswordHash()
                )
        );

        assertTrue(
                studentProfileRepository
                        .findByUser_Id(user.getId())
                        .isPresent()
        );
    }

    // =========================
    // Test 2: Duplicate Email
    // =========================

    @Test
    void register_ShouldRejectDuplicateEmail()
            throws Exception {

        String email = uniqueEmail();

        var firstResponse = registerStudent(
                email,
                uniqueStudentNumber()
        );

        assertEquals(
                201,
                firstResponse.statusCode()
        );

        var response = registerStudent(
                email,
                uniqueStudentNumber()
        );

        assertEquals(
                409,
                response.statusCode()
        );
    }

    // =========================
    // Test 3: Duplicate Student Number
    // =========================

    @Test
    void register_ShouldRejectDuplicateStudentNumber()
            throws Exception {

        String studentNumber =
                uniqueStudentNumber();

        var firstResponse = registerStudent(
                uniqueEmail(),
                studentNumber
        );

        assertEquals(
                201,
                firstResponse.statusCode()
        );

        var response = registerStudent(
                uniqueEmail(),
                studentNumber
        );

        assertEquals(
                409,
                response.statusCode()
        );
    }

    // =========================
    // Test 4: Successful Login
    // =========================

    @Test
    void login_ShouldReturnValidToken()
            throws Exception {

        String email = uniqueEmail();

        var registration = registerStudent(
                email,
                uniqueStudentNumber()
        );

        assertEquals(
                201,
                registration.statusCode()
        );

        var response = login(
                email,
                "Student@123"
        );

        assertEquals(
                200,
                response.statusCode()
        );

        JsonNode body =
                objectMapper.readTree(response.body());

        assertFalse(
                body.path("accessToken").asText().isBlank()
        );

        assertEquals(
                "Bearer",
                body.path("tokenType").asText()
        );

        String token = extractToken(response);

        var profileResponse = sendRequest(
                "GET",
                "/api/students/me",
                null,
                token
        );

        assertEquals(
                200,
                profileResponse.statusCode()
        );
    }

    // =========================
    // Test 5: Wrong Password
    // =========================

    @Test
    void login_ShouldRejectWrongPassword()
            throws Exception {

        String email = uniqueEmail();

        var registration = registerStudent(
                email,
                uniqueStudentNumber()
        );

        assertEquals(
                201,
                registration.statusCode()
        );

        var response = login(
                email,
                "WrongPassword"
        );

        assertEquals(
                401,
                response.statusCode()
        );
    }

    // =========================
    // Test 6: Missing JWT
    // =========================

    @Test
    void students_ShouldRejectMissingToken()
            throws Exception {

        var response = sendRequest(
                "GET",
                "/api/students/me",
                null,
                null
        );

        assertEquals(
                401,
                response.statusCode()
        );
    }

    // =========================
    // Test 7: Invalid JWT
    // =========================

    @Test
    void students_ShouldRejectInvalidToken()
            throws Exception {

        var response = sendRequest(
                "GET",
                "/api/students/me",
                null,
                "invalid-jwt-token"
        );

        assertEquals(
                401,
                response.statusCode()
        );
    }

    // =========================
    // Test 8: Get Own Profile
    // =========================

    @Test
    void students_ShouldReturnOwnProfile()
            throws Exception {

        String email = uniqueEmail();

        String studentNumber =
                uniqueStudentNumber();

        var registration = registerStudent(
                email,
                studentNumber
        );

        assertEquals(
                201,
                registration.statusCode()
        );

        String token = extractToken(registration);

        var response = sendRequest(
                "GET",
                "/api/students/me",
                null,
                token
        );

        assertEquals(
                200,
                response.statusCode()
        );

        JsonNode body =
                objectMapper.readTree(response.body());

        assertEquals(
                studentNumber,
                body.path("studentNumber").asText()
        );
    }

    // =========================
    // Test 9: Student Access Admin API
    // =========================

    @Test
    void students_ShouldRejectStudentAccessToAdminAPI()
            throws Exception {

        var registration = registerStudent(
                uniqueEmail(),
                uniqueStudentNumber()
        );

        assertEquals(
                201,
                registration.statusCode()
        );

        String token = extractToken(registration);

        var response = sendRequest(
                "GET",
                "/api/students",
                null,
                token
        );

        assertEquals(
                403,
                response.statusCode()
        );
    }

    // =========================
    // Test 10: Admin Access
    // =========================

    @Test
    void students_ShouldAllowAdminAccess()
            throws Exception {

        String email = uniqueEmail();

        User admin = new User(
                email,
                passwordEncoder.encode(
                        "AdminTest@12345"
                ),
                Role.ADMIN
        );

        userRepository.saveAndFlush(admin);

        var loginResponse = login(
                email,
                "AdminTest@12345"
        );

        assertEquals(
                200,
                loginResponse.statusCode()
        );

        String token =
                extractToken(loginResponse);

        var response = sendRequest(
                "GET",
                "/api/students",
                null,
                token
        );

        assertEquals(
                200,
                response.statusCode()
        );

        assertTrue(
                objectMapper
                        .readTree(response.body())
                        .isArray()
        );
    }

    // =========================
    // Test 11: Invalid Registration
    // =========================

    @Test
    void register_ShouldRejectInvalidData()
            throws Exception {

        Map<String, Object> body = Map.of(
                "email", "invalid-email",
                "password", "123",
                "studentNumber", "",
                "fullName", "",
                "department", "",
                "academicLevel", -1
        );

        var response = sendRequest(
                "POST",
                "/api/auth/register",
                body,
                null
        );

        assertEquals(
                400,
                response.statusCode()
        );

        JsonNode error =
                objectMapper.readTree(response.body());

        assertTrue(
                error.path("fieldErrors").has("email")
        );

        assertTrue(
                error.path("fieldErrors")
                        .has("academicLevel")
        );
    }

    // =========================
    // Test 12: Forbidden Update
    // =========================

    @Test
    void students_ShouldRejectDepartmentChange()
            throws Exception {

        var registration = registerStudent(
                uniqueEmail(),
                uniqueStudentNumber()
        );

        assertEquals(
                201,
                registration.statusCode()
        );

        String token = extractToken(registration);

        Map<String, Object> body = Map.of(
                "fullName", "Updated Student",
                "department", "Information Systems",
                "academicLevel", 3
        );

        var response = sendRequest(
                "PUT",
                "/api/students/me",
                body,
                token
        );

        assertEquals(
                403,
                response.statusCode()
        );
    }

    // =========================
    // Helper Methods
    // =========================

    private HttpResponse<String> registerStudent(
            String email,
            String studentNumber)
            throws Exception {

        Map<String, Object> body = Map.of(
                "email", email,
                "password", "Student@123",
                "studentNumber", studentNumber,
                "fullName", "Integration Test Student",
                "department", "Computer Science",
                "academicLevel", 3
        );

        return sendRequest(
                "POST",
                "/api/auth/register",
                body,
                null
        );
    }

    private HttpResponse<String> login(
            String email,
            String password)
            throws Exception {

        Map<String, Object> body = Map.of(
                "email", email,
                "password", password
        );

        return sendRequest(
                "POST",
                "/api/auth/login",
                body,
                null
        );
    }

    private String extractToken(
            HttpResponse<String> response)
            throws Exception {

        String token = objectMapper
                .readTree(response.body())
                .path("accessToken")
                .asText();

        assertFalse(token.isBlank());

        return token;
    }

    private String uniqueEmail() {

        return UUID.randomUUID()
                + "@university.com";
    }

    private String uniqueStudentNumber() {

        return "STU-" + UUID.randomUUID()
                .toString()
                .substring(0, 20);
    }

    private HttpResponse<String> sendRequest(
            String method,
            String path,
            Object body,
            String token)
            throws Exception {

        HttpRequest.Builder builder =
                HttpRequest.newBuilder()
                        .uri(
                                URI.create(
                                        "http://localhost:"
                                                + port
                                                + path
                                )
                        )
                        .timeout(Duration.ofSeconds(30))
                        .header(
                                "Content-Type",
                                "application/json"
                        );

        if (token != null) {

            builder.header(
                    "Authorization",
                    "Bearer " + token
            );
        }

        HttpRequest.BodyPublisher publisher =
                body == null

                        ? HttpRequest.BodyPublishers
                                .noBody()

                        : HttpRequest.BodyPublishers
                                .ofString(
                                        objectMapper
                                                .writeValueAsString(body)
                                );

        HttpRequest request = builder
                .method(method, publisher)
                .build();

        return httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );
    }
}