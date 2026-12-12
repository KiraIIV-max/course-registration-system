package com.courseregistration.grade.service;

import com.courseregistration.grade.client.AuthClient;
import com.courseregistration.grade.client.CourseClient;

import com.courseregistration.grade.dto.CourseCreditResponse;
import com.courseregistration.grade.dto.GpaResponse;
import com.courseregistration.grade.dto.StudentProfileResponse;

import com.courseregistration.grade.entity.Grade;
import com.courseregistration.grade.repository.GradeRepository;

import feign.FeignException;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GpaService {

    private static final BigDecimal MAX_GPA =
            new BigDecimal("4.00");

    private final GradeRepository gradeRepository;
    private final AuthClient authClient;
    private final CourseClient courseClient;

    public GpaService(
            GradeRepository gradeRepository,
            AuthClient authClient,
            CourseClient courseClient) {

        this.gradeRepository = gradeRepository;
        this.authClient = authClient;
        this.courseClient = courseClient;
    }

    // Student GPA

    public GpaResponse getMyGpa(Jwt jwt) {

        requireRole(jwt, "STUDENT");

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
                || !student.userId().toString()
                        .equals(jwt.getSubject())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid student profile response"
            );
        }

        return calculateGpa(student.id(), jwt);
    }

    // Admin Gets Student GPA

    public GpaResponse getStudentGpa(
            Long studentId,
            Jwt jwt) {

        requireRole(jwt, "ADMIN");

        if (studentId == null || studentId <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student ID must be positive"
            );
        }

        StudentProfileResponse student;

        try {

            student = authClient.getStudentById(
                    studentId,
                    bearerToken(jwt)
            );

        } catch (FeignException exception) {

            throw mapFeignException(
                    exception,
                    "Auth Service"
            );
        }

        if (student == null
                || !studentId.equals(student.id())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid student profile response"
            );
        }

        return calculateGpa(studentId, jwt);
    }

    // Calculate Weighted GPA

    private GpaResponse calculateGpa(
            Long studentId,
            Jwt jwt) {

        List<Grade> grades =
                gradeRepository.findByStudentId(
                        studentId
                );

        BigDecimal totalPoints =
                BigDecimal.ZERO;

        int totalCreditHours = 0;

        int passedCourses = 0;

        int failedCourses = 0;

        Map<Long, Integer> creditHoursCache =
                new HashMap<>();

        for (Grade grade : grades) {

            Integer creditHours =
                    creditHoursCache.computeIfAbsent(
                            grade.getCourseId(),
                            courseId -> getCreditHours(
                                    courseId,
                                    jwt
                            )
                    );

            BigDecimal gradePoints =
                    convertScoreToPoints(
                            grade.getScore()
                    );

            BigDecimal weightedPoints =
                    gradePoints.multiply(
                            BigDecimal.valueOf(
                                    creditHours
                            )
                    );

            totalPoints =
                    totalPoints.add(weightedPoints);

            totalCreditHours += creditHours;

            if (grade.getScore().compareTo(
                    BigDecimal.valueOf(60)) >= 0) {

                passedCourses++;

            } else {

                failedCourses++;
            }
        }

        BigDecimal gpa =
                BigDecimal.ZERO.setScale(2);

        if (totalCreditHours > 0) {

            gpa = totalPoints.divide(
                    BigDecimal.valueOf(
                            totalCreditHours
                    ),
                    2,
                    RoundingMode.HALF_UP
            );
        }

        return new GpaResponse(

                studentId,

                gpa,

                MAX_GPA,

                totalCreditHours,

                grades.size(),

                passedCourses,

                failedCourses
        );
    }

    // Convert Score Into Grade Points

    private BigDecimal convertScoreToPoints(
            BigDecimal score) {

        if (score.compareTo(
                BigDecimal.valueOf(90)) >= 0) {

            return new BigDecimal("4.0");
        }

        if (score.compareTo(
                BigDecimal.valueOf(85)) >= 0) {

            return new BigDecimal("3.5");
        }

        if (score.compareTo(
                BigDecimal.valueOf(80)) >= 0) {

            return new BigDecimal("3.0");
        }

        if (score.compareTo(
                BigDecimal.valueOf(75)) >= 0) {

            return new BigDecimal("2.5");
        }

        if (score.compareTo(
                BigDecimal.valueOf(70)) >= 0) {

            return new BigDecimal("2.0");
        }

        if (score.compareTo(
                BigDecimal.valueOf(65)) >= 0) {

            return new BigDecimal("1.5");
        }

        if (score.compareTo(
                BigDecimal.valueOf(60)) >= 0) {

            return new BigDecimal("1.0");
        }

        return BigDecimal.ZERO;
    }

    // Get Course Credit Hours

    private Integer getCreditHours(
            Long courseId,
            Jwt jwt) {

        CourseCreditResponse course;

        try {

            course = courseClient.getCourseById(
                    courseId,
                    bearerToken(jwt)
            );

        } catch (FeignException exception) {

            throw mapFeignException(
                    exception,
                    "Course Service"
            );
        }

        if (course == null
                || !courseId.equals(course.id())
                || course.creditHours() == null
                || course.creditHours() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid course credit hours"
            );
        }

        return course.creditHours();
    }

    // Authorization

    private void requireRole(
            Jwt jwt,
            String requiredRole) {

        if (jwt == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        if (!requiredRole.equals(
                jwt.getClaimAsString("role"))) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied"
            );
        }
    }

    // Bearer Token

    private String bearerToken(Jwt jwt) {

        return "Bearer " + jwt.getTokenValue();
    }

    // Downstream Error Handling

    private ResponseStatusException mapFeignException(
            FeignException exception,
            String serviceName) {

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

            default -> new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    serviceName + " is unavailable"
            );
        };
    }
}
