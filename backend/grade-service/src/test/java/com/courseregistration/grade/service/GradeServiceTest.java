package com.courseregistration.grade.service;

import com.courseregistration.grade.client.AuthClient;
import com.courseregistration.grade.client.EnrollmentClient;
import com.courseregistration.grade.dto.*;
import com.courseregistration.grade.entity.Grade;
import com.courseregistration.grade.repository.GradeRepository;

import feign.FeignException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.SimpleTransactionStatus;

import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GradeServiceTest {

    @Mock
    private GradeRepository gradeRepository;

    @Mock
    private AuthClient authClient;

    @Mock
    private EnrollmentClient enrollmentClient;

    @Mock
    private PlatformTransactionManager transactionManager;

    private GradeService gradeService;

    private Jwt adminJwt;

    private Jwt studentJwt;

    @BeforeEach
    void setUp() {

        gradeService = new GradeService(
            gradeRepository,
            authClient,
            enrollmentClient,
            transactionManager
        );

        adminJwt = createJwt("ADMIN", "1");

        studentJwt = createJwt("STUDENT", "5");
    }

    // ========================================
    // CREATE GRADE
    // ========================================

    @Test
    void shouldCreateGradeSuccessfully() {

        when(gradeRepository.existsByEnrollmentId(10L))
            .thenReturn(false);

        when(enrollmentClient.getEnrollmentById(
            eq(10L), anyString()
        )).thenReturn(enrollment("ENROLLED"));

        when(transactionManager.getTransaction(
            any(TransactionDefinition.class)
        )).thenReturn(new SimpleTransactionStatus());

        when(gradeRepository.saveAndFlush(any(Grade.class)))
            .thenAnswer(invocation ->
                invocation.getArgument(0)
            );

        GradeResponse response = gradeService.createGrade(
            new CreateGradeRequest(
                10L,
                new BigDecimal("85.50")
            ),
            adminJwt
        );

        assertEquals(10L, response.enrollmentId());
        assertEquals(100L, response.studentId());
        assertEquals(20L, response.courseId());

        assertEquals(
            new BigDecimal("85.50"),
            response.score()
        );

        verify(gradeRepository)
            .saveAndFlush(any(Grade.class));

        verify(transactionManager)
            .commit(any());
    }

    @Test
    void shouldRejectDuplicateGrade() {

        when(gradeRepository.existsByEnrollmentId(10L))
            .thenReturn(true);

        ResponseStatusException exception =
            assertThrows(
                ResponseStatusException.class,
                () -> gradeService.createGrade(
                    new CreateGradeRequest(
                        10L,
                        new BigDecimal("85")
                    ),
                    adminJwt
                )
            );

        assertEquals(
            HttpStatus.CONFLICT,
            exception.getStatusCode()
        );

        verifyNoInteractions(enrollmentClient);
    }

    @Test
    void shouldRejectPendingEnrollment() {

        when(enrollmentClient.getEnrollmentById(
            eq(10L), anyString()
        )).thenReturn(enrollment("PENDING"));

        ResponseStatusException exception =
            assertThrows(
                ResponseStatusException.class,
                () -> gradeService.createGrade(
                    new CreateGradeRequest(
                        10L,
                        new BigDecimal("85")
                    ),
                    adminJwt
                )
            );

        assertEquals(
            HttpStatus.CONFLICT,
            exception.getStatusCode()
        );

        verify(gradeRepository, never())
            .saveAndFlush(any());
    }

    @Test
    void shouldRejectWithdrawingEnrollment() {

        when(enrollmentClient.getEnrollmentById(
            eq(10L), anyString()
        )).thenReturn(enrollment("WITHDRAWING"));

        ResponseStatusException exception =
            assertThrows(
                ResponseStatusException.class,
                () -> gradeService.createGrade(
                    new CreateGradeRequest(
                        10L,
                        new BigDecimal("85")
                    ),
                    adminJwt
                )
            );

        assertEquals(
            HttpStatus.CONFLICT,
            exception.getStatusCode()
        );
    }

    @Test
    void shouldRejectInvalidScore() {

        ResponseStatusException exception =
            assertThrows(
                ResponseStatusException.class,
                () -> gradeService.createGrade(
                    new CreateGradeRequest(
                        10L,
                        new BigDecimal("101")
                    ),
                    adminJwt
                )
            );

        assertEquals(
            HttpStatus.BAD_REQUEST,
            exception.getStatusCode()
        );

        verifyNoInteractions(gradeRepository);
    }

    @Test
    void shouldRejectInvalidEnrollmentId() {

        ResponseStatusException exception =
            assertThrows(
                ResponseStatusException.class,
                () -> gradeService.createGrade(
                    new CreateGradeRequest(
                        0L,
                        new BigDecimal("85")
                    ),
                    adminJwt
                )
            );

        assertEquals(
            HttpStatus.BAD_REQUEST,
            exception.getStatusCode()
        );
    }

    @Test
    void shouldRejectStudentCreatingGrade() {

        ResponseStatusException exception =
            assertThrows(
                ResponseStatusException.class,
                () -> gradeService.createGrade(
                    new CreateGradeRequest(
                        10L,
                        new BigDecimal("85")
                    ),
                    studentJwt
                )
            );

        assertEquals(
            HttpStatus.FORBIDDEN,
            exception.getStatusCode()
        );

        verifyNoInteractions(gradeRepository);
    }

    @Test
    void shouldRejectUnauthenticatedRequest() {

        ResponseStatusException exception =
            assertThrows(
                ResponseStatusException.class,
                () -> gradeService.getAllGrades(null)
            );

        assertEquals(
            HttpStatus.UNAUTHORIZED,
            exception.getStatusCode()
        );
    }

    @Test
    void shouldHandleMissingEnrollment() {

        FeignException exception =
            mock(FeignException.class);

        when(exception.status()).thenReturn(404);

        when(enrollmentClient.getEnrollmentById(
            eq(10L), anyString()
        )).thenThrow(exception);

        ResponseStatusException result =
            assertThrows(
                ResponseStatusException.class,
                () -> gradeService.createGrade(
                    new CreateGradeRequest(
                        10L,
                        new BigDecimal("85")
                    ),
                    adminJwt
                )
            );

        assertEquals(
            HttpStatus.NOT_FOUND,
            result.getStatusCode()
        );
    }

    @Test
    void shouldHandleUnavailableEnrollmentService() {

        FeignException exception =
            mock(FeignException.class);

        when(exception.status()).thenReturn(503);

        when(enrollmentClient.getEnrollmentById(
            eq(10L), anyString()
        )).thenThrow(exception);

        ResponseStatusException result =
            assertThrows(
                ResponseStatusException.class,
                () -> gradeService.createGrade(
                    new CreateGradeRequest(
                        10L,
                        new BigDecimal("85")
                    ),
                    adminJwt
                )
            );

        assertEquals(
            HttpStatus.SERVICE_UNAVAILABLE,
            result.getStatusCode()
        );
    }

    @Test
    void shouldRejectInvalidEnrollmentResponse() {

        when(enrollmentClient.getEnrollmentById(
            eq(10L), anyString()
        )).thenReturn(null);

        ResponseStatusException exception =
            assertThrows(
                ResponseStatusException.class,
                () -> gradeService.createGrade(
                    new CreateGradeRequest(
                        10L,
                        new BigDecimal("85")
                    ),
                    adminJwt
                )
            );

        assertEquals(
            HttpStatus.BAD_GATEWAY,
            exception.getStatusCode()
        );
    }

    // ========================================
    // UPDATE AND DELETE
    // ========================================

    @Test
    void shouldUpdateGrade() {

        Grade grade = sampleGrade();

        when(gradeRepository.findById(1L))
            .thenReturn(Optional.of(grade));

        when(gradeRepository.saveAndFlush(grade))
            .thenReturn(grade);

        GradeResponse response =
            gradeService.updateGrade(
                1L,
                new UpdateGradeRequest(
                    new BigDecimal("95.50")
                ),
                adminJwt
            );

        assertEquals(
            new BigDecimal("95.50"),
            response.score()
        );
    }

    @Test
    void shouldDeleteGrade() {

        Grade grade = sampleGrade();

        when(gradeRepository.findById(1L))
            .thenReturn(Optional.of(grade));

        gradeService.deleteGrade(1L, adminJwt);

        verify(gradeRepository).delete(grade);

        verify(gradeRepository).flush();
    }

    @Test
    void shouldRejectMissingGrade() {

        when(gradeRepository.findById(99L))
            .thenReturn(Optional.empty());

        ResponseStatusException exception =
            assertThrows(
                ResponseStatusException.class,
                () -> gradeService.getGradeById(
                    99L,
                    adminJwt
                )
            );

        assertEquals(
            HttpStatus.NOT_FOUND,
            exception.getStatusCode()
        );
    }

    // ========================================
    // STUDENT AUTHORIZATION
    // ========================================

    @Test
    void shouldReturnOwnGrades() {

        when(authClient.getMyProfile(anyString()))
            .thenReturn(studentProfile());

        when(gradeRepository.findByStudentId(100L))
            .thenReturn(List.of(sampleGrade()));

        List<GradeResponse> grades =
            gradeService.getMyGrades(studentJwt);

        assertEquals(1, grades.size());

        assertEquals(
            100L,
            grades.getFirst().studentId()
        );
    }

    @Test
    void shouldAllowStudentToReadOwnGrade() {

        when(authClient.getMyProfile(anyString()))
            .thenReturn(studentProfile());

        when(gradeRepository.findById(1L))
            .thenReturn(Optional.of(sampleGrade()));

        GradeResponse response =
            gradeService.getGradeById(
                1L,
                studentJwt
            );

        assertEquals(100L, response.studentId());
    }

    @Test
    void shouldRejectAnotherStudentsGrade() {

        when(authClient.getMyProfile(anyString()))
            .thenReturn(studentProfile());

        Grade anotherGrade = new Grade(
            11L,
            200L,
            20L,
            new BigDecimal("90")
        );

        when(gradeRepository.findById(2L))
            .thenReturn(Optional.of(anotherGrade));

        ResponseStatusException exception =
            assertThrows(
                ResponseStatusException.class,
                () -> gradeService.getGradeById(
                    2L,
                    studentJwt
                )
            );

        assertEquals(
            HttpStatus.FORBIDDEN,
            exception.getStatusCode()
        );
    }

    @Test
    void shouldRejectStudentListingAllGrades() {

        ResponseStatusException exception =
            assertThrows(
                ResponseStatusException.class,
                () -> gradeService.getAllGrades(studentJwt)
            );

        assertEquals(
            HttpStatus.FORBIDDEN,
            exception.getStatusCode()
        );
    }

    @Test
    void shouldAllowAdminListingAllGrades() {

        when(gradeRepository.findAll())
            .thenReturn(List.of(sampleGrade()));

        List<GradeResponse> result =
            gradeService.getAllGrades(adminJwt);

        assertEquals(1, result.size());
    }

    @Test
    void shouldRejectInvalidStudentProfile() {

        when(authClient.getMyProfile(anyString()))
            .thenReturn(
                new StudentProfileResponse(
                    100L,
                    999L,
                    "ST100",
                    "Test Student",
                    "IS",
                    3
                )
            );

        ResponseStatusException exception =
            assertThrows(
                ResponseStatusException.class,
                () -> gradeService.getMyGrades(studentJwt)
            );

        assertEquals(
            HttpStatus.BAD_GATEWAY,
            exception.getStatusCode()
        );
    }

    // ========================================
    // HELPERS
    // ========================================

    private Jwt createJwt(
            String role,
            String subject
    ) {

        return Jwt.withTokenValue("test-token")

            .header("alg", "HS256")

            .claim("role", role)

            .subject(subject)

            .issuedAt(Instant.now())

            .expiresAt(
                Instant.now().plusSeconds(3600)
            )

            .build();
    }

    private EnrollmentResponse enrollment(
            String status
    ) {

        return new EnrollmentResponse(
            10L,
            100L,
            20L,
            status,
            Instant.now(),
            Instant.now()
        );
    }

    private StudentProfileResponse studentProfile() {

        return new StudentProfileResponse(
            100L,
            5L,
            "ST100",
            "Test Student",
            "IS",
            3
        );
    }

    private Grade sampleGrade() {

        return new Grade(
            10L,
            100L,
            20L,
            new BigDecimal("85")
        );
    }
}
