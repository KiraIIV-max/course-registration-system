package com.example.demo.service;

import com.example.demo.entity.Enrollment;
import com.example.demo.entity.EnrollmentStatus;
import com.example.demo.repository.EnrollmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;

@Service
public class EnrollmentTransactionService {
    private final EnrollmentRepository enrollmentRepository;

    public EnrollmentTransactionService(EnrollmentRepository enrollmentRepository) {
        this.enrollmentRepository = enrollmentRepository;
    }

    @Transactional(readOnly = true)
    public Optional<Enrollment> findStudentCourse(Long studentId, Long courseId) {
        return enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId);
    }

    @Transactional
    public Enrollment createRequestedEnrollment(Long studentId, Long courseId) {
        var existing = enrollmentRepository.findByStudentIdAndCourseIdForUpdate(studentId, courseId);
        if (existing.isEmpty()) {
            return enrollmentRepository.saveAndFlush(Enrollment.requested(studentId, courseId));
        }
        Enrollment enrollment = existing.get();
        if (enrollment.getStatus() == EnrollmentStatus.REJECTED) {
            enrollment.requestAgain();
            return enrollmentRepository.saveAndFlush(enrollment);
        }
        if (enrollment.getStatus() == EnrollmentStatus.WITHDRAWING) {
            throw conflict("Withdrawal is already in progress");
        }
        return enrollment;
    }

    @Transactional
    public Enrollment createPendingEnrollment(Long studentId, Long courseId) {
        var existing = enrollmentRepository.findByStudentIdAndCourseIdForUpdate(studentId, courseId);
        if (existing.isEmpty()) {
            return enrollmentRepository.saveAndFlush(new Enrollment(studentId, courseId));
        }
        Enrollment enrollment = existing.get();
        if (enrollment.getStatus() == EnrollmentStatus.WITHDRAWING) {
            throw conflict("Withdrawal is already in progress");
        }
        if (enrollment.getStatus() == EnrollmentStatus.REJECTED) enrollment.requestAgain();
        if (enrollment.getStatus() == EnrollmentStatus.REQUESTED) {
            enrollment.beginApproval();
            return enrollmentRepository.saveAndFlush(enrollment);
        }
        return enrollment;
    }

    @Transactional
    public Enrollment approveRequest(Long enrollmentId) {
        Enrollment enrollment = findEnrollmentForUpdate(enrollmentId);
        if (enrollment.getStatus() == EnrollmentStatus.ENROLLED || enrollment.getStatus() == EnrollmentStatus.PENDING) return enrollment;
        if (enrollment.getStatus() != EnrollmentStatus.REQUESTED) throw conflict("Only requested enrollments may be approved");
        enrollment.beginApproval();
        return enrollmentRepository.saveAndFlush(enrollment);
    }

    @Transactional
    public Enrollment rejectRequest(Long enrollmentId) {
        Enrollment enrollment = findEnrollmentForUpdate(enrollmentId);
        if (enrollment.getStatus() == EnrollmentStatus.REJECTED) return enrollment;
        if (enrollment.getStatus() != EnrollmentStatus.REQUESTED) throw conflict("Only unprocessed requests may be rejected");
        enrollment.reject();
        return enrollmentRepository.saveAndFlush(enrollment);
    }

    @Transactional
    public boolean cancelUnreservedRequest(Long studentId, Long courseId) {
        var existing = enrollmentRepository.findByStudentIdAndCourseIdForUpdate(studentId, courseId);
        if (existing.isEmpty()) return false;
        Enrollment enrollment = existing.get();
        if (enrollment.getStatus() == EnrollmentStatus.REQUESTED || enrollment.getStatus() == EnrollmentStatus.REJECTED) {
            enrollmentRepository.delete(enrollment);
            enrollmentRepository.flush();
            return true;
        }
        return false;
    }

    @Transactional
    public Enrollment confirmEnrollment(Long enrollmentId) {
        Enrollment enrollment = findEnrollmentForUpdate(enrollmentId);
        if (enrollment.getStatus() == EnrollmentStatus.ENROLLED) return enrollment;
        if (enrollment.getStatus() != EnrollmentStatus.PENDING) throw conflict("Enrollment cannot be confirmed");
        enrollment.confirmEnrollment();
        return enrollmentRepository.saveAndFlush(enrollment);
    }

    @Transactional
    public Enrollment startWithdrawal(Long studentId, Long courseId) {
        Enrollment enrollment = enrollmentRepository.findByStudentIdAndCourseIdForUpdate(studentId, courseId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enrollment not found"));
        if (enrollment.getStatus() == EnrollmentStatus.WITHDRAWING) return enrollment;
        if (enrollment.getStatus() != EnrollmentStatus.ENROLLED) throw conflict("Enrollment is not confirmed");
        enrollment.startWithdrawal();
        return enrollmentRepository.saveAndFlush(enrollment);
    }

    @Transactional
    public void completeWithdrawal(Long enrollmentId) {
        var existing = enrollmentRepository.findByIdForUpdate(enrollmentId);
        if (existing.isEmpty()) return;
        Enrollment enrollment = existing.get();
        if (enrollment.getStatus() != EnrollmentStatus.WITHDRAWING) throw conflict("Enrollment is not being withdrawn");
        enrollmentRepository.delete(enrollment);
        enrollmentRepository.flush();
    }

    @Transactional
    public Enrollment findEnrollmentForUpdate(Long enrollmentId) {
        return enrollmentRepository.findByIdForUpdate(enrollmentId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enrollment not found"));
    }

    @Transactional(readOnly = true)
    public Enrollment getEnrollmentById(Long enrollmentId) {
        return enrollmentRepository.findById(enrollmentId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enrollment not found"));
    }

    @Transactional(readOnly = true)
    public List<Enrollment> getStudentEnrollments(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId);
    }

    @Transactional(readOnly = true)
    public List<Enrollment> getCourseEnrollments(Long courseId) {
        return enrollmentRepository.findByCourseId(courseId);
    }

    @Transactional(readOnly = true)
    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Enrollment> getRequestedEnrollments() {
        return enrollmentRepository.findByStatus(EnrollmentStatus.REQUESTED);
    }

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
