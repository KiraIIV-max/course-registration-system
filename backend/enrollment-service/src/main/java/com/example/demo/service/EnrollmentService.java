package com.example.demo.service;

import com.example.demo.client.AuthClient;
import com.example.demo.client.CourseClient;

import com.example.demo.dto.EnrollmentResponse;
import com.example.demo.dto.StudentProfileResponse;

import com.example.demo.entity.Enrollment;
import com.example.demo.entity.EnrollmentStatus;

import com.example.demo.mapper.EnrollmentMapper;

import feign.FeignException;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.dao.DataIntegrityViolationException;

import org.springframework.http.HttpStatus;

import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.stereotype.Service;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EnrollmentService {

    private final EnrollmentTransactionService transactionService;

    private final AuthClient authClient;

    private final CourseClient courseClient;

    private final String internalApiKey;

    private final TransactionTemplate transactionTemplate;

    public EnrollmentService(
            EnrollmentTransactionService transactionService,
            AuthClient authClient,
            CourseClient courseClient,
            PlatformTransactionManager transactionManager,
            @Value("${internal.api-key}") String internalApiKey
    ) {

        this.transactionService = transactionService;

        this.authClient = authClient;

        this.courseClient = courseClient;

        this.internalApiKey = internalApiKey;

        this.transactionTemplate =
                new TransactionTemplate(transactionManager);

        if (internalApiKey == null || internalApiKey.isBlank()) {

            throw new IllegalArgumentException(
                    "Internal API key must be configured"
            );
        }
    }

    // ==========================================
    // ENROLL STUDENT
    // ==========================================

    public EnrollmentResponse enroll(
            Long requestedStudentId,
            Long courseId,
            Jwt jwt
    ) {

        validateId(courseId, "Course");

        Long studentId =
                resolveStudentId(
                        requestedStudentId,
                        jwt
                );

        Enrollment pendingEnrollment;

        try {

            pendingEnrollment =
                    transactionService.createPendingEnrollment(
                            studentId,
                            courseId
                    );

        } catch (DataIntegrityViolationException exception) {

            // Another request may have created
            // the same enrollment concurrently.

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Enrollment already exists or is being processed"
            );
        }

        Long enrollmentId =
                pendingEnrollment.getId();

        return transactionTemplate.execute(status -> {

            Enrollment enrollment =
                    transactionService.findEnrollmentForUpdate(
                            enrollmentId
                    );

            // Already completed

            if (enrollment.getStatus()
                    == EnrollmentStatus.ENROLLED) {

                return EnrollmentMapper.toResponse(
                        enrollment
                );
            }

            if (enrollment.getStatus()
                    != EnrollmentStatus.PENDING) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Enrollment cannot be processed"
                );
            }

            // Reserve course seat through OpenFeign

            try {

                courseClient.reserveSeat(

                        enrollment.getCourseId(),

                        enrollment.getReservationId(),

                        internalApiKey
                );

            } catch (FeignException exception) {

                throw mapCourseException(exception);
            }

            // Confirm local enrollment

            Enrollment confirmedEnrollment =
                    transactionService.confirmEnrollment(
                            enrollmentId
                    );

            return EnrollmentMapper.toResponse(
                    confirmedEnrollment
            );
        });
    }

    // ==========================================
    // WITHDRAW STUDENT
    // ==========================================

    public void withdraw(
            Long requestedStudentId,
            Long courseId,
            Jwt jwt
    ) {

        validateId(courseId, "Course");

        Long studentId =
                resolveStudentId(
                        requestedStudentId,
                        jwt
                );

        Enrollment enrollment =
                transactionService.startWithdrawal(
                        studentId,
                        courseId
                );

        Long enrollmentId = enrollment.getId();

        transactionTemplate.executeWithoutResult(status -> {

            Enrollment currentEnrollment =
                    transactionService.findEnrollmentForUpdate(
                            enrollmentId
                    );

            if (currentEnrollment.getStatus()
                    != EnrollmentStatus.WITHDRAWING) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Enrollment is not being withdrawn"
                );
            }

            // Release the same reservation

            try {

                courseClient.releaseSeat(

                        currentEnrollment.getCourseId(),

                        currentEnrollment.getReservationId(),

                        internalApiKey
                );

            } catch (FeignException exception) {

                throw mapCourseException(exception);
            }

            // Remove enrollment after successful release

            transactionService.completeWithdrawal(
                    enrollmentId
            );
        });
    }

    // ==========================================
    // GET AUTHENTICATED STUDENT ENROLLMENTS
    // ==========================================

    public List<EnrollmentResponse> getMyEnrollments(
            Jwt jwt
    ) {

        requireStudent(jwt);

        Long studentId =
                resolveStudentId(null, jwt);

        return transactionService
                .getStudentEnrollments(studentId)
                .stream()
                .map(EnrollmentMapper::toResponse)
                .toList();
    }

    // ==========================================
    // GET ALL ENROLLMENTS - ADMIN
    // ==========================================

    public List<EnrollmentResponse> getAllEnrollments(
            Jwt jwt
    ) {

        requireAdmin(jwt);

        return transactionService
                .getAllEnrollments()
                .stream()
                .map(EnrollmentMapper::toResponse)
                .toList();
    }

    // ==========================================
    // GET ENROLLMENT BY ID
    // ==========================================

    public EnrollmentResponse getEnrollmentById(
            Long enrollmentId,
            Jwt jwt
    ) {

        validateId(enrollmentId, "Enrollment");

        Enrollment enrollment =
                transactionService.getEnrollmentById(
                        enrollmentId
                );

        String role = jwt.getClaimAsString("role");

        if ("ADMIN".equals(role)) {

            return EnrollmentMapper.toResponse(
                    enrollment
            );
        }

        Long studentId =
                resolveStudentId(null, jwt);

        if (!enrollment.getStudentId().equals(studentId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access to this enrollment is denied"
            );
        }

        return EnrollmentMapper.toResponse(
                enrollment
        );
    }

    // ==========================================
    // GET ENROLLMENTS BY STUDENT - ADMIN
    // ==========================================

    public List<EnrollmentResponse> getStudentEnrollments(
            Long studentId,
            Jwt jwt
    ) {

        requireAdmin(jwt);

        validateId(studentId, "Student");

        return transactionService
                .getStudentEnrollments(studentId)
                .stream()
                .map(EnrollmentMapper::toResponse)
                .toList();
    }

    // ==========================================
    // GET ENROLLMENTS BY COURSE - ADMIN
    // ==========================================

    public List<EnrollmentResponse> getCourseEnrollments(
            Long courseId,
            Jwt jwt
    ) {

        requireAdmin(jwt);

        validateId(courseId, "Course");

        return transactionService
                .getCourseEnrollments(courseId)
                .stream()
                .map(EnrollmentMapper::toResponse)
                .toList();
    }

    // ==========================================
    // RESOLVE AND VERIFY STUDENT IDENTITY
    // ==========================================

    private Long resolveStudentId(
            Long requestedStudentId,
            Jwt jwt
    ) {

        String role =
                jwt.getClaimAsString("role");

        String authorization =
                "Bearer " + jwt.getTokenValue();

        try {

            // Student can only manage own enrollments

            if ("STUDENT".equals(role)) {

                StudentProfileResponse profile =
                        authClient.getMyProfile(
                                authorization
                        );

                Long actualStudentId = profile.id();

                validateId(actualStudentId, "Student");

                if (requestedStudentId != null
                        && !requestedStudentId.equals(
                                actualStudentId
                        )) {

                    throw new ResponseStatusException(
                            HttpStatus.FORBIDDEN,
                            "Students can only manage their own enrollments"
                    );
                }

                return actualStudentId;
            }

            // Admin can manage another student's enrollment

            if ("ADMIN".equals(role)) {

                validateId(
                        requestedStudentId,
                        "Student"
                );

                StudentProfileResponse profile =
                        authClient.getStudentById(

                                requestedStudentId,

                                authorization
                        );

                if (!requestedStudentId.equals(profile.id())) {

                    throw new ResponseStatusException(
                            HttpStatus.BAD_GATEWAY,
                            "Invalid student profile response"
                    );
                }

                return profile.id();
            }

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Unsupported user role"
            );

        } catch (FeignException exception) {

            throw mapAuthException(exception);
        }
    }

    // ==========================================
    // AUTH SERVICE ERROR HANDLING
    // ==========================================

    private ResponseStatusException mapAuthException(
            FeignException exception
    ) {

        return switch (exception.status()) {

            case 401 -> new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication failed"
            );

            case 403 -> new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Student profile access denied"
            );

            case 404 -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Student profile not found"
            );

            default -> new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Auth Service is temporarily unavailable"
            );
        };
    }

    // ==========================================
    // COURSE SERVICE ERROR HANDLING
    // ==========================================

    private ResponseStatusException mapCourseException(
            FeignException exception
    ) {

        return switch (exception.status()) {

            case 400 -> new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid course reservation request"
            );

            case 404 -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Course or reservation not found"
            );

            case 409 -> new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Course reservation conflict"
            );

            case 401, 403 -> new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Internal course authentication failed"
            );

            default -> new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Course Service is temporarily unavailable"
            );
        };
    }

    // ==========================================
    // VALIDATE IDS
    // ==========================================

    private void validateId(
            Long id,
            String name
    ) {

        if (id == null || id <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    name + " ID must be greater than zero"
            );
        }
    }

    // ==========================================
    // ROLE VALIDATION
    // ==========================================

    private void requireAdmin(Jwt jwt) {

        if (!"ADMIN".equals(
                jwt.getClaimAsString("role")
        )) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Admin role is required"
            );
        }
    }

    private void requireStudent(Jwt jwt) {

        if (!"STUDENT".equals(
                jwt.getClaimAsString("role")
        )) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Student role is required"
            );
        }
    }
}
