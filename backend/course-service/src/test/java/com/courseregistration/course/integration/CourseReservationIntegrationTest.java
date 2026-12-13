package com.courseregistration.course.integration;

import com.courseregistration.course.entity.Course;
import com.courseregistration.course.entity.ReservationStatus;

import com.courseregistration.course.repository.CourseRepository;
import com.courseregistration.course.repository.CourseSeatReservationRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.courseregistration.course.service.CourseDependencies;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import static org.mockito.Mockito.verify;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import org.springframework.test.context.ActiveProfiles;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "internal.api-key=reservation-integration-test-key"
        }
)
@ActiveProfiles("test")
class CourseReservationIntegrationTest {

    @MockitoBean
    private CourseDependencies dependencies;

    private static final String INTERNAL_KEY =
            "reservation-integration-test-key";

    @LocalServerPort
    private int port;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CourseSeatReservationRepository reservationRepository;

    private final HttpClient httpClient =
            HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();

    private final List<Long> courseIds =
            new ArrayList<>();

    private final List<UUID> reservationIds =
            new ArrayList<>();

    private Long courseId;

    private UUID reservationId;

    // ==========================================
    // TEST SETUP
    // ==========================================

    @BeforeEach
    void setUp() {

        courseId = createCourse(2);

        reservationId = newReservationId();
    }

    @AfterEach
    void cleanUp() {

        reservationRepository.deleteAllById(
                reservationIds
        );

        reservationRepository.flush();

        courseRepository.deleteAllById(
                courseIds
        );

        courseRepository.flush();

        reservationIds.clear();

        courseIds.clear();
    }

    // ==========================================
    // TEST 01 - RESERVE SEAT
    // ==========================================

    @Test
    void shouldReserveSeatSuccessfully()
            throws Exception {

        assertEquals(
                200,
                reserve(courseId, reservationId)
        );

        assertEquals(1, seatsTaken(courseId));

        assertEquals(
                ReservationStatus.RESERVED,
                reservationRepository
                        .findById(reservationId)
                        .orElseThrow()
                        .getStatus()
        );
    }

    // ==========================================
    // TEST 02 - DUPLICATE RESERVATION
    // ==========================================

    @Test
    void shouldNotReserveSameSeatTwice()
            throws Exception {

        assertEquals(
                200,
                reserve(courseId, reservationId)
        );

        assertEquals(
                200,
                reserve(courseId, reservationId)
        );

        assertEquals(1, seatsTaken(courseId));
    }

    // ==========================================
    // TEST 03 - FULL COURSE
    // ==========================================

    @Test
    void shouldRejectReservationWhenCourseIsFull()
            throws Exception {

        Long singleSeatCourseId = createCourse(1);

        UUID secondReservationId = newReservationId();

        assertEquals(
                200,
                reserve(
                        singleSeatCourseId,
                        reservationId
                )
        );

        assertEquals(
                409,
                reserve(
                        singleSeatCourseId,
                        secondReservationId
                )
        );

        assertEquals(
                1,
                seatsTaken(singleSeatCourseId)
        );

        assertFalse(
                reservationRepository.existsById(
                        secondReservationId
                )
        );
    }

    // ==========================================
    // TEST 04 - RELEASE SEAT
    // ==========================================

    @Test
    void shouldReleaseSeatSuccessfully()
            throws Exception {

        assertEquals(
                200,
                reserve(courseId, reservationId)
        );

        assertEquals(
                200,
                release(courseId, reservationId)
        );

        assertEquals(0, seatsTaken(courseId));

        var reservation =
                reservationRepository
                        .findById(reservationId)
                        .orElseThrow();

        assertEquals(
                ReservationStatus.RELEASED,
                reservation.getStatus()
        );

        assertNotNull(reservation.getReleasedAt());
    }

    // ==========================================
    // TEST 05 - DUPLICATE RELEASE
    // ==========================================

    @Test
    void shouldNotReleaseSameSeatTwice()
            throws Exception {

        UUID otherReservationId = newReservationId();

        assertEquals(
                200,
                reserve(courseId, reservationId)
        );

        assertEquals(
                200,
                reserve(courseId, otherReservationId)
        );

        assertEquals(
                200,
                release(courseId, reservationId)
        );

        assertEquals(
                200,
                release(courseId, reservationId)
        );

        assertEquals(1, seatsTaken(courseId));
    }

    // ==========================================
    // TEST 06 - UNKNOWN RESERVATION
    // ==========================================

    @Test
    void shouldRejectUnknownReservation()
            throws Exception {

        assertEquals(
                404,
                release(courseId, reservationId)
        );

        assertEquals(0, seatsTaken(courseId));
    }

    // ==========================================
    // TEST 07 - UNKNOWN COURSE
    // ==========================================

    @Test
    void shouldRejectUnknownCourse()
            throws Exception {

        assertEquals(
                404,
                reserve(Long.MAX_VALUE, reservationId)
        );
    }

    // ==========================================
    // TEST 08 - REUSE RELEASED RESERVATION
    // ==========================================

    @Test
    void shouldRejectReleasedReservationReuse()
            throws Exception {

        assertEquals(
                200,
                reserve(courseId, reservationId)
        );

        assertEquals(
                200,
                release(courseId, reservationId)
        );

        assertEquals(
                409,
                reserve(courseId, reservationId)
        );

        assertEquals(0, seatsTaken(courseId));
    }

    // ==========================================
    // TEST 09 - RESERVATION COURSE MISMATCH
    // ==========================================

    @Test
    void shouldRejectReservationForDifferentCourse()
            throws Exception {

        Long anotherCourseId = createCourse(2);

        assertEquals(
                200,
                reserve(courseId, reservationId)
        );

        assertEquals(
                409,
                reserve(anotherCourseId, reservationId)
        );

        assertEquals(
                409,
                release(anotherCourseId, reservationId)
        );

        assertEquals(1, seatsTaken(courseId));

        assertEquals(
                0,
                seatsTaken(anotherCourseId)
        );
    }

    // ==========================================
    // TEST 10 - MISSING INTERNAL API KEY
    // ==========================================

    @Test
    void shouldRejectMissingInternalApiKey()
            throws Exception {

        int status = sendRequest(
                reservationPath(
                        courseId,
                        "reserve",
                        reservationId
                ),
                null,
                null
        );

        assertEquals(401, status);

        assertEquals(0, seatsTaken(courseId));
    }

    // ==========================================
    // TEST 11 - INVALID INTERNAL API KEY
    // ==========================================

    @Test
    void shouldRejectInvalidInternalApiKey()
            throws Exception {

        int status = sendRequest(
                reservationPath(
                        courseId,
                        "reserve",
                        reservationId
                ),
                "incorrect-key",
                null
        );

        assertEquals(401, status);

        assertEquals(0, seatsTaken(courseId));
    }

    // ==========================================
    // TEST 12 - STUDENT JWT WITHOUT INTERNAL KEY
    // ==========================================

    @Test
    void shouldRejectStudentJwtWithoutInternalKey()
            throws Exception {

        String token = createStudentToken();

        int status = sendRequest(
                reservationPath(
                        courseId,
                        "reserve",
                        reservationId
                ),
                null,
                token
        );

        assertEquals(401, status);

        assertEquals(0, seatsTaken(courseId));
    }

    // ==========================================
    // TEST 13 - CONCURRENT LAST SEAT
    // ==========================================

    @Test
    void shouldPreventConcurrentOverbooking()
            throws Exception {

        Long singleSeatCourseId = createCourse(1);

        UUID secondReservationId = newReservationId();

        try (var executor =
                     Executors.newFixedThreadPool(2)) {

            var first = executor.submit(() ->
                    reserve(
                            singleSeatCourseId,
                            reservationId
                    )
            );

            var second = executor.submit(() ->
                    reserve(
                            singleSeatCourseId,
                            secondReservationId
                    )
            );

            int firstStatus =
                    first.get(20, TimeUnit.SECONDS);

            int secondStatus =
                    second.get(20, TimeUnit.SECONDS);

            assertEquals(
                    List.of(200, 409),
                    List.of(firstStatus, secondStatus)
                            .stream()
                            .sorted()
                            .toList()
            );
        }

        assertEquals(
                1,
                seatsTaken(singleSeatCourseId)
        );
    }

    // ==========================================
    // TEST 14 - CONCURRENT SAME RESERVATION
    // ==========================================

    @Test
    void shouldHandleConcurrentDuplicateReservation()
            throws Exception {

        try (var executor =
                     Executors.newFixedThreadPool(2)) {

            var first = executor.submit(() ->
                    reserve(courseId, reservationId)
            );

            var second = executor.submit(() ->
                    reserve(courseId, reservationId)
            );

            assertEquals(
                    200,
                    first.get(20, TimeUnit.SECONDS)
            );

            assertEquals(
                    200,
                    second.get(20, TimeUnit.SECONDS)
            );
        }

        assertEquals(1, seatsTaken(courseId));
    }

    // ==========================================
    // TEST 15 - CONCURRENT RELEASE
    // ==========================================

    @Test
    void shouldHandleConcurrentDuplicateRelease()
            throws Exception {

        UUID otherReservationId = newReservationId();

        assertEquals(
                200,
                reserve(courseId, reservationId)
        );

        assertEquals(
                200,
                reserve(courseId, otherReservationId)
        );

        try (var executor =
                     Executors.newFixedThreadPool(2)) {

            var first = executor.submit(() ->
                    release(courseId, reservationId)
            );

            var second = executor.submit(() ->
                    release(courseId, reservationId)
            );

            assertEquals(
                    200,
                    first.get(20, TimeUnit.SECONDS)
            );

            assertEquals(
                    200,
                    second.get(20, TimeUnit.SECONDS)
            );
        }

        assertEquals(1, seatsTaken(courseId));
    }

    // ==========================================
    // TEST 16 - INVALID UUID
    // ==========================================

    @Test
    void shouldRejectInvalidUuidFormat()
            throws Exception {

        int status = sendRequest(
                "/internal/courses/"
                        + courseId
                        + "/reserve/invalid-uuid",
                INTERNAL_KEY,
                null
        );

        assertEquals(400, status);

        assertEquals(0, seatsTaken(courseId));
    }

    // ==========================================
    // TEST 17 - DELETE COURSE WITHOUT RESERVATIONS
    // ==========================================

    @Test
    void shouldDeleteCourseWithoutReservations()
            throws Exception {

        assertEquals(0, seatsTaken(courseId));

        assertFalse(
                reservationRepository
                        .existsByCourse_Id(courseId)
        );

        HttpResponse<String> response =
                deleteCourse(courseId);

        assertEquals(
                204,
                response.statusCode()
        );

        Course archived = courseRepository
                .findById(courseId)
                .orElseThrow();

        assertTrue(archived.isArchived());
        assertFalse(archived.isAvailable());

        verify(dependencies)
                .requireNoEnrollments(courseId);
    }

    // ==========================================
    // TEST 18 - DELETE COURSE WITH ACTIVE RESERVATION
    // ==========================================

    @Test
    void shouldRejectDeletingCourseWithActiveReservation()
            throws Exception {

        assertEquals(
                200,
                reserve(courseId, reservationId)
        );

        assertEquals(1, seatsTaken(courseId));

        HttpResponse<String> response =
                deleteCourse(courseId);

        assertEquals(
                409,
                response.statusCode()
        );

        assertTrue(
                response.body().contains(
                        "Course has occupied seats or active reservations"
                )
        );

        assertFalse(courseRepository
                .findById(courseId)
                .orElseThrow()
                .isArchived());

        assertTrue(
                courseRepository.existsById(courseId)
        );

        assertEquals(1, seatsTaken(courseId));

        assertEquals(
                ReservationStatus.RESERVED,
                reservationRepository
                        .findById(reservationId)
                        .orElseThrow()
                        .getStatus()
        );
    }

    // ==========================================
    // TEST 19 - DELETE COURSE WITH RELEASED HISTORY
    // ==========================================

    @Test
    void shouldArchiveCourseWithReleasedHistory()
            throws Exception {

        assertEquals(
                200,
                reserve(courseId, reservationId)
        );

        assertEquals(
                200,
                release(courseId, reservationId)
        );

        assertEquals(0, seatsTaken(courseId));

        assertTrue(
                reservationRepository
                        .existsByCourse_Id(courseId)
        );

        HttpResponse<String> response =
                deleteCourse(courseId);

        assertEquals(
                204,
                response.statusCode()
        );

        assertTrue(courseRepository
                .findById(courseId)
                .orElseThrow()
                .isArchived());

        verify(dependencies)
                .requireNoEnrollments(courseId);

        assertTrue(
                courseRepository.existsById(courseId)
        );

        assertEquals(0, seatsTaken(courseId));

        var reservation =
                reservationRepository
                        .findById(reservationId)
                        .orElseThrow();

        assertEquals(
                ReservationStatus.RELEASED,
                reservation.getStatus()
        );

        assertNotNull(reservation.getReleasedAt());
    }

    // ==========================================
    // CREATE TEST COURSE
    // ==========================================

    private Long createCourse(int capacity) {

        String courseCode = "TEST-"
                + UUID.randomUUID()
                .toString()
                .substring(0, 12);

        Course course = new Course(
                courseCode,
                "Reservation Test Course",
                "Temporary integration test course",
                3,
                capacity,
                "Test Instructor",
                "Fall 2026"
        );

        Course savedCourse =
                courseRepository.saveAndFlush(course);

        courseIds.add(savedCourse.getId());

        return savedCourse.getId();
    }

    private UUID newReservationId() {

        UUID id = UUID.randomUUID();

        reservationIds.add(id);

        return id;
    }

    // ==========================================
    // READ OCCUPIED SEATS
    // ==========================================

    private int seatsTaken(Long id) {

        return courseRepository
                .findById(id)
                .orElseThrow()
                .getSeatsTaken();
    }

    // ==========================================
    // RESERVATION HTTP REQUESTS
    // ==========================================

    private int reserve(
            Long id,
            UUID reservation
    ) throws Exception {

        return sendRequest(
                reservationPath(
                        id,
                        "reserve",
                        reservation
                ),
                INTERNAL_KEY,
                null
        );
    }

    private int release(
            Long id,
            UUID reservation
    ) throws Exception {

        return sendRequest(
                reservationPath(
                        id,
                        "release",
                        reservation
                ),
                INTERNAL_KEY,
                null
        );
    }

    private String reservationPath(
            Long id,
            String operation,
            UUID reservation
    ) {

        return "/internal/courses/"
                + id
                + "/"
                + operation
                + "/"
                + reservation;
    }

    private int sendRequest(
            String path,
            String apiKey,
            String token
    ) throws Exception {

        HttpRequest.Builder builder =
                HttpRequest.newBuilder()
                        .uri(URI.create(
                                "http://localhost:"
                                        + port
                                        + path
                        ))
                        .timeout(Duration.ofSeconds(15))
                        .POST(
                                HttpRequest.BodyPublishers.noBody()
                        );

        if (apiKey != null) {

            builder.header(
                    "X-Internal-Api-Key",
                    apiKey
            );
        }

        if (token != null) {

            builder.header(
                    "Authorization",
                    "Bearer " + token
            );
        }

        HttpResponse<String> response =
                httpClient.send(
                        builder.build(),
                        HttpResponse.BodyHandlers.ofString()
                );

        return response.statusCode();
    }

    // ==========================================
    // DELETE COURSE HTTP REQUEST
    // ==========================================

    private HttpResponse<String> deleteCourse(Long id)
            throws Exception {

        String token = createAdminToken();

        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(URI.create(
                                "http://localhost:"
                                        + port
                                        + "/api/courses/"
                                        + id
                        ))
                        .timeout(Duration.ofSeconds(15))
                        .header(
                                "Authorization",
                                "Bearer " + token
                        )
                        .DELETE()
                        .build();

        return httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );
    }

    // ==========================================
    // GENERATE STUDENT JWT FOR TESTING
    // ==========================================

    private String createStudentToken()
            throws Exception {

        return createToken("STUDENT");
    }

    // ==========================================
    // GENERATE ADMIN JWT FOR TESTING
    // ==========================================

    private String createAdminToken()
            throws Exception {

        return createToken("ADMIN");
    }

    // ==========================================
    // GENERATE TEST JWT
    // ==========================================

    private String createToken(String role)
            throws Exception {

        long now =
                Instant.now().getEpochSecond();

        String header =
                """
                {"alg":"HS256","typ":"JWT"}
                """;

        String payload = """
                {
                    "sub":"1",
                    "iss":"auth-service",
                    "role":"%s",
                    "email":"test@example.com",
                    "iat":%d,
                    "exp":%d
                }
                """.formatted(
                        role,
                        now,
                        now + 300
                );

        String unsignedToken =
                base64Url(header.getBytes(
                        StandardCharsets.UTF_8
                ))
                + "."
                + base64Url(payload.getBytes(
                        StandardCharsets.UTF_8
                ));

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
