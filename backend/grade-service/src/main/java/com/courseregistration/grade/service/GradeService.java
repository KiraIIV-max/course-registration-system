package com.courseregistration.grade.service;

import com.courseregistration.grade.client.AuthClient;
import com.courseregistration.grade.client.EnrollmentClient;

import com.courseregistration.grade.dto.CreateGradeRequest;
import com.courseregistration.grade.dto.UpdateGradeRequest;
import com.courseregistration.grade.dto.GradeResponse;
import com.courseregistration.grade.dto.EnrollmentResponse;
import com.courseregistration.grade.dto.StudentProfileResponse;

import com.courseregistration.grade.entity.Grade;
import com.courseregistration.grade.mapper.GradeMapper;
import com.courseregistration.grade.repository.GradeRepository;

import feign.FeignException;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class GradeService {

    private final GradeRepository gradeRepository;

    private final AuthClient authClient;

    private final EnrollmentClient enrollmentClient;

    private final TransactionTemplate transactionTemplate;

    public GradeService(

            GradeRepository gradeRepository,

            AuthClient authClient,

            EnrollmentClient enrollmentClient,

            PlatformTransactionManager transactionManager

    ) {

        this.gradeRepository = gradeRepository;

        this.authClient = authClient;

        this.enrollmentClient = enrollmentClient;

        this.transactionTemplate =
                new TransactionTemplate(transactionManager);
    }

    // ========================================
    // CREATE GRADE
    // ========================================

    public GradeResponse createGrade(

            CreateGradeRequest request,

            Jwt jwt

    ) {

        requireAdmin(jwt);

        validateId(
            request.enrollmentId(),
            "Enrollment ID"
        );

        validateScore(request.score());

        if (gradeRepository.existsByEnrollmentId(
                request.enrollmentId())) {

            throw new ResponseStatusException(

                HttpStatus.CONFLICT,

                "A grade already exists for this enrollment"
            );
        }

        // Verify enrollment before opening write transaction

        EnrollmentResponse enrollment =
                getConfirmedEnrollment(
                    request.enrollmentId(),
                    jwt
                );

        return transactionTemplate.execute(status -> {

            if (gradeRepository.existsByEnrollmentId(
                    request.enrollmentId())) {

                throw new ResponseStatusException(

                    HttpStatus.CONFLICT,

                    "A grade already exists for this enrollment"
                );
            }

            Grade grade = new Grade(

                enrollment.id(),

                enrollment.studentId(),

                enrollment.courseId(),

                request.score()
            );

            Grade savedGrade =
                    gradeRepository.saveAndFlush(grade);

            return GradeMapper.toResponse(savedGrade);
        });
    }

    // ========================================
    // UPDATE GRADE
    // ========================================

    @Transactional
    public GradeResponse updateGrade(

            Long gradeId,

            UpdateGradeRequest request,

            Jwt jwt

    ) {

        requireAdmin(jwt);

        validateId(gradeId, "Grade ID");

        validateScore(request.score());

        Grade grade = findGrade(gradeId);

        grade.updateScore(request.score());

        Grade updatedGrade =
                gradeRepository.saveAndFlush(grade);

        return GradeMapper.toResponse(updatedGrade);
    }

    // ========================================
    // DELETE GRADE
    // ========================================

    @Transactional
    public void deleteGrade(

            Long gradeId,

            Jwt jwt

    ) {

        requireAdmin(jwt);

        validateId(gradeId, "Grade ID");

        Grade grade = findGrade(gradeId);

        gradeRepository.delete(grade);

        gradeRepository.flush();
    }

    // ========================================
    // GET ALL GRADES
    // ========================================

    @Transactional(readOnly = true)
    public List<GradeResponse> getAllGrades(Jwt jwt) {

        requireAdmin(jwt);

        return gradeRepository.findAll()

                .stream()

                .map(GradeMapper::toResponse)

                .toList();
    }

    // ========================================
    // GET GRADE BY ID
    // ========================================

    public GradeResponse getGradeById(

            Long gradeId,

            Jwt jwt

    ) {

        validateId(gradeId, "Grade ID");

        String role = getRole(jwt);

        if ("ADMIN".equals(role)) {

            return GradeMapper.toResponse(
                findGrade(gradeId)
            );
        }

        if (!"STUDENT".equals(role)) {

            throw new ResponseStatusException(

                HttpStatus.FORBIDDEN,

                "Access denied"
            );
        }

        Long studentId = resolveStudentId(jwt);

        Grade grade = findGrade(gradeId);

        if (!grade.getStudentId().equals(studentId)) {

            throw new ResponseStatusException(

                HttpStatus.FORBIDDEN,

                "You cannot access another student's grade"
            );
        }

        return GradeMapper.toResponse(grade);
    }

    // ========================================
    // GET MY GRADES
    // ========================================

    public List<GradeResponse> getMyGrades(Jwt jwt) {

        requireStudent(jwt);

        Long studentId = resolveStudentId(jwt);

        return gradeRepository.findByStudentId(studentId)

                .stream()

                .map(GradeMapper::toResponse)

                .toList();
    }

    // ========================================
    // GET GRADES BY STUDENT
    // ========================================

    @Transactional(readOnly = true)
    public List<GradeResponse> getGradesByStudent(

            Long studentId,

            Jwt jwt

    ) {

        requireAdmin(jwt);

        validateId(studentId, "Student ID");

        return gradeRepository.findByStudentId(studentId)

                .stream()

                .map(GradeMapper::toResponse)

                .toList();
    }

    // ========================================
    // GET GRADES BY COURSE
    // ========================================

    @Transactional(readOnly = true)
    public List<GradeResponse> getGradesByCourse(

            Long courseId,

            Jwt jwt

    ) {

        requireAdmin(jwt);

        validateId(courseId, "Course ID");

        return gradeRepository.findByCourseId(courseId)

                .stream()

                .map(GradeMapper::toResponse)

                .toList();
    }

    // ========================================
    // FIND GRADE
    // ========================================

    private Grade findGrade(Long gradeId) {

        return gradeRepository.findById(gradeId)

                .orElseThrow(() ->
                    new ResponseStatusException(

                        HttpStatus.NOT_FOUND,

                        "Grade not found"
                    )
                );
    }

    // ========================================
    // VERIFY ENROLLMENT
    // ========================================

    private EnrollmentResponse getConfirmedEnrollment(

            Long enrollmentId,

            Jwt jwt

    ) {

        EnrollmentResponse enrollment;

        try {

            enrollment =
                    enrollmentClient.getEnrollmentById(

                        enrollmentId,

                        bearerToken(jwt)
                    );

        } catch (FeignException exception) {

            throw mapFeignException(
                exception,
                "Enrollment Service"
            );
        }

        if (enrollment == null
                || !enrollmentId.equals(enrollment.id())
                || enrollment.studentId() == null
                || enrollment.studentId() <= 0
                || enrollment.courseId() == null
                || enrollment.courseId() <= 0) {

            throw new ResponseStatusException(

                HttpStatus.BAD_GATEWAY,

                "Invalid Enrollment Service response"
            );
        }

        if (!"ENROLLED".equals(enrollment.status())) {

            throw new ResponseStatusException(

                HttpStatus.CONFLICT,

                "Grade requires a confirmed enrollment"
            );
        }

        return enrollment;
    }

    // ========================================
    // RESOLVE STUDENT PROFILE ID
    // ========================================

    private Long resolveStudentId(Jwt jwt) {

        StudentProfileResponse student;

        try {

            student = authClient.getMyProfile(
                bearerToken(jwt)
            );

        } catch (FeignException exception) {

            throw mapFeignException(
                exception,
                "Auth Service"
            );
        }

        if (student == null
                || student.id() == null
                || student.id() <= 0
                || student.userId() == null
                || !student.userId().toString().equals(
                    jwt.getSubject()
                )) {

            throw new ResponseStatusException(

                HttpStatus.BAD_GATEWAY,

                "Invalid student profile response"
            );
        }

        return student.id();
    }

    // ========================================
    // AUTHORIZATION
    // ========================================

    private void requireAdmin(Jwt jwt) {

        if (!"ADMIN".equals(getRole(jwt))) {

            throw new ResponseStatusException(

                HttpStatus.FORBIDDEN,

                "Administrator access required"
            );
        }
    }

    private void requireStudent(Jwt jwt) {

        if (!"STUDENT".equals(getRole(jwt))) {

            throw new ResponseStatusException(

                HttpStatus.FORBIDDEN,

                "Student access required"
            );
        }
    }

    private String getRole(Jwt jwt) {

        if (jwt == null) {

            throw new ResponseStatusException(

                HttpStatus.UNAUTHORIZED,

                "Authentication required"
            );
        }

        return jwt.getClaimAsString("role");
    }

    private String bearerToken(Jwt jwt) {

        if (jwt == null) {

            throw new ResponseStatusException(

                HttpStatus.UNAUTHORIZED,

                "Authentication required"
            );
        }

        return "Bearer " + jwt.getTokenValue();
    }

    // ========================================
    // VALIDATION
    // ========================================

    private void validateId(

            Long id,

            String fieldName

    ) {

        if (id == null || id <= 0) {

            throw new ResponseStatusException(

                HttpStatus.BAD_REQUEST,

                fieldName + " must be positive"
            );
        }
    }

    private void validateScore(BigDecimal score) {

        if (score == null
                || score.compareTo(BigDecimal.ZERO) < 0
                || score.compareTo(
                    BigDecimal.valueOf(100)
                ) > 0
                || score.stripTrailingZeros().scale() > 2) {

            throw new ResponseStatusException(

                HttpStatus.BAD_REQUEST,

                "Score must be between 0 and 100 "
                    + "with at most two decimal places"
            );
        }
    }

    // ========================================
    // DOWNSTREAM ERROR HANDLING
    // ========================================

    private ResponseStatusException mapFeignException(

            FeignException exception,

            String serviceName

    ) {

        return switch (exception.status()) {

            case 400 -> new ResponseStatusException(

                HttpStatus.BAD_REQUEST,

                serviceName + " rejected the request"
            );

            case 401 -> new ResponseStatusException(

                HttpStatus.UNAUTHORIZED,

                "Authentication failed"
            );

            case 403 -> new ResponseStatusException(

                HttpStatus.FORBIDDEN,

                serviceName + " denied access"
            );

            case 404 -> new ResponseStatusException(

                HttpStatus.NOT_FOUND,

                serviceName + " resource not found"
            );

            case 409 -> new ResponseStatusException(

                HttpStatus.CONFLICT,

                serviceName + " reported a conflict"
            );

            default -> new ResponseStatusException(

                HttpStatus.SERVICE_UNAVAILABLE,

                serviceName + " is unavailable"
            );
        };
    }
}
