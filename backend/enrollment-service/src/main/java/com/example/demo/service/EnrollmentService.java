package com.example.demo.service;

import com.example.demo.client.AuthClient;
import com.example.demo.client.CourseClient;
import com.example.demo.dto.CourseTimingResponse;
import com.example.demo.dto.EnrollmentResponse;
import com.example.demo.dto.StudentProfileResponse;
import com.example.demo.dto.StudentAccountStatusResponse;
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
import java.util.Locale;

@Service
public class EnrollmentService {
    private static final int MAX_CREDIT_HOURS = 18;
    private final EnrollmentTransactionService transactionService;
    private final AuthClient authClient;
    private final CourseClient courseClient;
    private final String internalApiKey;
    private final TransactionTemplate transactionTemplate;

    public EnrollmentService(EnrollmentTransactionService transactionService,
            AuthClient authClient, CourseClient courseClient,
            PlatformTransactionManager transactionManager,
            @Value("${internal.api-key}") String internalApiKey) {
        this.transactionService = transactionService;
        this.authClient = authClient;
        this.courseClient = courseClient;
        this.internalApiKey = internalApiKey;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        if (internalApiKey == null || internalApiKey.isBlank()) {
            throw new IllegalArgumentException("Internal API key must be configured");
        }
    }

    // All write operations are serialized in the single enrollment-service instance.
    // Existing per-enrollment database locks and reservation UUIDs remain in use.
    public synchronized EnrollmentResponse enroll(Long requestedStudentId, Long courseId, Jwt jwt) {
        validateId(courseId, "Course");
        Long studentId = resolveStudentId(requestedStudentId, jwt);
        boolean admin = "ADMIN".equals(role(jwt));
        if (admin) requireEnabledStudent(studentId, jwt);

        Enrollment existing = transactionService.findStudentCourse(studentId, courseId).orElse(null);
        if (existing != null) {
            if (existing.getStatus() == EnrollmentStatus.ENROLLED) return EnrollmentMapper.toResponse(existing);
            if (existing.getStatus() == EnrollmentStatus.WITHDRAWING) throw conflict("Withdrawal is already in progress");
            // PENDING may already have a remote reservation. Resume with the same UUID.
            if (existing.getStatus() == EnrollmentStatus.PENDING) return finishReservation(existing.getId());
            if (!admin && existing.getStatus() == EnrollmentStatus.REQUESTED) return EnrollmentMapper.toResponse(existing);
        }

        validateEnrollmentRules(studentId, courseId, jwt);
        try {
            if (!admin) return EnrollmentMapper.toResponse(transactionService.createRequestedEnrollment(studentId, courseId));
            Enrollment pending = transactionService.createPendingEnrollment(studentId, courseId);
            return finishReservation(pending.getId());
        } catch (DataIntegrityViolationException exception) {
            throw conflict("Enrollment already exists or is being processed");
        }
    }

    public synchronized EnrollmentResponse approve(Long enrollmentId, Jwt jwt) {
        requireAdmin(jwt);
        validateId(enrollmentId, "Enrollment");
        Enrollment existing = transactionService.getEnrollmentById(enrollmentId);
        requireEnabledStudent(existing.getStudentId(), jwt);
        if (existing.getStatus() == EnrollmentStatus.ENROLLED) return EnrollmentMapper.toResponse(existing);
        if (existing.getStatus() == EnrollmentStatus.PENDING) return finishReservation(enrollmentId);
        if (existing.getStatus() != EnrollmentStatus.REQUESTED) throw conflict("Only requested enrollments may be approved");
        validateEnrollmentRules(existing.getStudentId(), existing.getCourseId(), jwt);
        transactionService.approveRequest(enrollmentId);
        return finishReservation(enrollmentId);
    }

    public synchronized EnrollmentResponse reject(Long enrollmentId, Jwt jwt) {
        requireAdmin(jwt);
        validateId(enrollmentId, "Enrollment");
        return EnrollmentMapper.toResponse(transactionService.rejectRequest(enrollmentId));
    }

    public List<EnrollmentResponse> getRequests(Jwt jwt) {
        requireAdmin(jwt);
        return transactionService.getRequestedEnrollments().stream().map(EnrollmentMapper::toResponse).toList();
    }

    private EnrollmentResponse finishReservation(Long enrollmentId) {
        return transactionTemplate.execute(status -> {
            Enrollment enrollment = transactionService.findEnrollmentForUpdate(enrollmentId);
            if (enrollment.getStatus() == EnrollmentStatus.ENROLLED) return EnrollmentMapper.toResponse(enrollment);
            if (enrollment.getStatus() != EnrollmentStatus.PENDING) throw conflict("Enrollment cannot be processed");
            try {
                courseClient.reserveSeat(enrollment.getCourseId(), enrollment.getReservationId(), internalApiKey);
            } catch (FeignException exception) {
                throw mapCourseException(exception);
            }
            return EnrollmentMapper.toResponse(transactionService.confirmEnrollment(enrollmentId));
        });
    }

    public synchronized void withdraw(Long requestedStudentId, Long courseId, Jwt jwt) {
        validateId(courseId, "Course");
        Long studentId = resolveStudentId(requestedStudentId, jwt);
        if (transactionService.cancelUnreservedRequest(studentId, courseId)) return;
        Enrollment enrollment = transactionService.startWithdrawal(studentId, courseId);
        Long enrollmentId = enrollment.getId();
        transactionTemplate.executeWithoutResult(status -> {
            Enrollment current = transactionService.findEnrollmentForUpdate(enrollmentId);
            if (current.getStatus() != EnrollmentStatus.WITHDRAWING) throw conflict("Enrollment is not being withdrawn");
            try {
                courseClient.releaseSeat(current.getCourseId(), current.getReservationId(), internalApiKey);
            } catch (FeignException exception) {
                throw mapCourseException(exception);
            }
            transactionService.completeWithdrawal(enrollmentId);
        });
    }

    private void validateEnrollmentRules(Long studentId, Long courseId, Jwt jwt) {
        CourseTimingResponse target = getCourseTiming(courseId, jwt);
        if (!Boolean.TRUE.equals(target.registrationOpen())) throw conflict("Course registration period is closed");
        long totalHours = target.creditHours();
        for (Enrollment enrollment : transactionService.getStudentEnrollments(studentId)) {
            if (courseId.equals(enrollment.getCourseId())) continue;
            // Count unresolved reservations and withdrawals conservatively until completed.
            if (enrollment.getStatus() != EnrollmentStatus.ENROLLED
                    && enrollment.getStatus() != EnrollmentStatus.PENDING
                    && enrollment.getStatus() != EnrollmentStatus.WITHDRAWING) continue;
            CourseTimingResponse other = getCourseTiming(enrollment.getCourseId(), jwt);
            if (!semesterKey(target.semester()).equals(semesterKey(other.semester()))) continue;
            totalHours += other.creditHours();
            if (overlaps(target, other)) throw conflict("Schedule conflict with course " + other.courseCode());
        }
        if (totalHours > MAX_CREDIT_HOURS) throw conflict("Maximum of 18 credit hours per semester exceeded");
    }

    private String semesterKey(String semester) {
        return semester == null ? "" : semester.trim().toLowerCase(Locale.ROOT);
    }

    private boolean overlaps(CourseTimingResponse first, CourseTimingResponse second) {
        return first.dayOfWeek() != null && first.dayOfWeek() == second.dayOfWeek()
            && first.startTime().isBefore(second.endTime()) && second.startTime().isBefore(first.endTime());
    }

    private CourseTimingResponse getCourseTiming(Long courseId, Jwt jwt) {
        CourseTimingResponse course;
        try {
            course = courseClient.getTiming(courseId, bearer(jwt));
        } catch (FeignException exception) {
            throw mapReadException(exception, "Course Service");
        }
        if (course == null || !courseId.equals(course.courseId()) || course.creditHours() == null
                || course.creditHours() <= 0 || course.registrationOpen() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid Course Service response");
        }
        boolean noSchedule = course.dayOfWeek() == null && course.startTime() == null && course.endTime() == null;
        if (!noSchedule && (course.dayOfWeek() == null || course.startTime() == null || course.endTime() == null
                || !course.startTime().isBefore(course.endTime()))) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid course schedule");
        }
        return course;
    }

    private void requireEnabledStudent(Long studentId, Jwt jwt) {
        StudentAccountStatusResponse account;
        try {
            account = authClient.getStudentStatus(studentId, bearer(jwt));
        } catch (FeignException exception) {
            throw mapReadException(exception, "Auth Service");
        }
        if (account == null || !studentId.equals(account.studentId()) || account.enabled() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid student account status");
        }
        if (!account.enabled()) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Student account is disabled");
    }

    public List<EnrollmentResponse> getMyEnrollments(Jwt jwt) {
        requireStudent(jwt);
        Long studentId = resolveStudentId(null, jwt);
        return transactionService.getStudentEnrollments(studentId).stream().map(EnrollmentMapper::toResponse).toList();
    }

    public List<EnrollmentResponse> getAllEnrollments(Jwt jwt) {
        requireAdmin(jwt);
        return transactionService.getAllEnrollments().stream().map(EnrollmentMapper::toResponse).toList();
    }

    public EnrollmentResponse getEnrollmentById(Long enrollmentId, Jwt jwt) {
        validateId(enrollmentId, "Enrollment");
        if ("ADMIN".equals(role(jwt))) {
            requireAdmin(jwt);
            return EnrollmentMapper.toResponse(transactionService.getEnrollmentById(enrollmentId));
        }
        Long studentId = resolveStudentId(null, jwt);
        Enrollment enrollment = transactionService.getEnrollmentById(enrollmentId);
        if (!enrollment.getStudentId().equals(studentId)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access to this enrollment is denied");
        return EnrollmentMapper.toResponse(enrollment);
    }

    public List<EnrollmentResponse> getStudentEnrollments(Long studentId, Jwt jwt) {
        requireAdmin(jwt);
        validateId(studentId, "Student");
        return transactionService.getStudentEnrollments(studentId).stream().map(EnrollmentMapper::toResponse).toList();
    }

    public List<EnrollmentResponse> getCourseEnrollments(Long courseId, Jwt jwt) {
        requireAdmin(jwt);
        validateId(courseId, "Course");
        return transactionService.getCourseEnrollments(courseId).stream().map(EnrollmentMapper::toResponse).toList();
    }

    private Long resolveStudentId(Long requestedStudentId, Jwt jwt) {
        String role = role(jwt);
        try {
            if ("STUDENT".equals(role)) {
                StudentProfileResponse profile = authClient.getMyProfile(bearer(jwt));
                if (profile == null || profile.id() == null || profile.id() <= 0) {
                    throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid student profile response");
                }
                if (requestedStudentId != null && !requestedStudentId.equals(profile.id())) {
                    throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Students can only manage their own enrollments");
                }
                return profile.id();
            }
            if ("ADMIN".equals(role)) {
                requireAdmin(jwt);
                validateId(requestedStudentId, "Student");
                StudentProfileResponse profile = authClient.getStudentById(requestedStudentId, bearer(jwt));
                if (profile == null || !requestedStudentId.equals(profile.id())) {
                    throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid student profile response");
                }
                return profile.id();
            }
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unsupported user role");
        } catch (FeignException exception) {
            throw mapReadException(exception, "Auth Service");
        }
    }

    private ResponseStatusException mapReadException(FeignException exception, String serviceName) {
        return switch (exception.status()) {
            case 400 -> new ResponseStatusException(HttpStatus.BAD_REQUEST, serviceName + " rejected the request");
            case 401 -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication failed");
            case 403 -> new ResponseStatusException(HttpStatus.FORBIDDEN, serviceName + " denied access");
            case 404 -> new ResponseStatusException(HttpStatus.NOT_FOUND, serviceName + " resource not found");
            default -> new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, serviceName + " is temporarily unavailable");
        };
    }

    private ResponseStatusException mapCourseException(FeignException exception) {
        return switch (exception.status()) {
            case 400 -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid course reservation request");
            case 404 -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course or reservation not found");
            case 409 -> conflict("Course reservation conflict (capacity or registration period)");
            case 401, 403 -> new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Internal course authentication failed");
            default -> new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Course Service is temporarily unavailable");
        };
    }

    private void validateId(Long id, String name) {
        if (id == null || id <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, name + " ID must be greater than zero");
    }

    private String role(Jwt jwt) {
        if (jwt == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        return jwt.getClaimAsString("role");
    }

    private String bearer(Jwt jwt) { return "Bearer " + jwt.getTokenValue(); }

    private void requireAdmin(Jwt jwt) {
        if (!"ADMIN".equals(role(jwt))) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin role is required");
        try {
            authClient.verifyAdmin(Long.valueOf(jwt.getSubject()), bearer(jwt));
        } catch (NumberFormatException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid user identifier");
        } catch (FeignException exception) {
            throw mapReadException(exception, "Auth Service");
        }
    }

    private void requireStudent(Jwt jwt) {
        if (!"STUDENT".equals(role(jwt))) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Student role is required");
    }

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
