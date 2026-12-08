package com.example.demo.service;

import com.example.demo.entity.Enrollment;
import com.example.demo.entity.EnrollmentStatus;
import com.example.demo.repository.EnrollmentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EnrollmentTransactionService {

    private final EnrollmentRepository enrollmentRepository;

    public EnrollmentTransactionService(
            EnrollmentRepository enrollmentRepository
    ) {
        this.enrollmentRepository = enrollmentRepository;
    }

    // ==========================================
    // CREATE OR RESUME PENDING ENROLLMENT
    // ==========================================

    @Transactional
    public Enrollment createPendingEnrollment(
            Long studentId,
            Long courseId
    ) {

        var existingEnrollment =
                enrollmentRepository
                        .findByStudentIdAndCourseIdForUpdate(
                                studentId,
                                courseId
                        );

        if (existingEnrollment.isPresent()) {

            Enrollment enrollment =
                    existingEnrollment.get();

            if (enrollment.getStatus()
                    == EnrollmentStatus.WITHDRAWING) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Withdrawal is already in progress"
                );
            }

            return enrollment;
        }

        Enrollment enrollment =
                new Enrollment(studentId, courseId);

        return enrollmentRepository.saveAndFlush(
                enrollment
        );
    }

    // ==========================================
    // CONFIRM ENROLLMENT
    // ==========================================

    @Transactional
    public Enrollment confirmEnrollment(
            Long enrollmentId
    ) {

        Enrollment enrollment =
                findEnrollmentForUpdate(enrollmentId);

        if (enrollment.getStatus()
                == EnrollmentStatus.ENROLLED) {

            return enrollment;
        }

        if (enrollment.getStatus()
                != EnrollmentStatus.PENDING) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Enrollment cannot be confirmed"
            );
        }

        enrollment.confirmEnrollment();

        return enrollmentRepository.saveAndFlush(
                enrollment
        );
    }

    // ==========================================
    // START WITHDRAWAL
    // ==========================================

    @Transactional
    public Enrollment startWithdrawal(
            Long studentId,
            Long courseId
    ) {

        Enrollment enrollment =
                enrollmentRepository
                        .findByStudentIdAndCourseIdForUpdate(
                                studentId,
                                courseId
                        )
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Enrollment not found"
                                )
                        );

        if (enrollment.getStatus()
                == EnrollmentStatus.PENDING) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Enrollment is still pending"
            );
        }

        if (enrollment.getStatus()
                == EnrollmentStatus.WITHDRAWING) {

            return enrollment;
        }

        enrollment.startWithdrawal();

        return enrollmentRepository.saveAndFlush(
                enrollment
        );
    }

    // ==========================================
    // COMPLETE WITHDRAWAL
    // ==========================================

    @Transactional
    public void completeWithdrawal(
            Long enrollmentId
    ) {

        var existingEnrollment =
                enrollmentRepository.findByIdForUpdate(
                        enrollmentId
                );

        if (existingEnrollment.isEmpty()) {
            return;
        }

        Enrollment enrollment =
                existingEnrollment.get();

        if (enrollment.getStatus()
                != EnrollmentStatus.WITHDRAWING) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Enrollment is not being withdrawn"
            );
        }

        enrollmentRepository.delete(enrollment);

        enrollmentRepository.flush();
    }

    // ==========================================
    // FIND ENROLLMENT WITH LOCK
    // ==========================================

    @Transactional
    public Enrollment findEnrollmentForUpdate(
            Long enrollmentId
    ) {

        return enrollmentRepository
                .findByIdForUpdate(enrollmentId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Enrollment not found"
                        )
                );
    }

    // ==========================================
    // READ OPERATIONS
    // ==========================================

    @Transactional(readOnly = true)
    public Enrollment getEnrollmentById(
            Long enrollmentId
    ) {

        return enrollmentRepository
                .findById(enrollmentId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Enrollment not found"
                        )
                );
    }

    @Transactional(readOnly = true)
    public List<Enrollment> getStudentEnrollments(
            Long studentId
    ) {

        return enrollmentRepository
                .findByStudentId(studentId);
    }

    @Transactional(readOnly = true)
    public List<Enrollment> getCourseEnrollments(
            Long courseId
    ) {

        return enrollmentRepository
                .findByCourseId(courseId);
    }

    @Transactional(readOnly = true)
    public List<Enrollment> getAllEnrollments() {

        return enrollmentRepository.findAll();
    }
}
