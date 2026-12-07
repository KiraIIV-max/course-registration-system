package com.example.demo.repository;

import com.example.demo.entity.Enrollment;
import com.example.demo.entity.EnrollmentStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EnrollmentRepository
        extends JpaRepository<Enrollment, Long> {

    Optional<Enrollment> findByStudentIdAndCourseId(
            Long studentId,
            Long courseId
    );

    boolean existsByStudentIdAndCourseId(
            Long studentId,
            Long courseId
    );

    Optional<Enrollment> findByReservationId(
            UUID reservationId
    );

    List<Enrollment> findByStudentId(
            Long studentId
    );

    List<Enrollment> findByCourseId(
            Long courseId
    );

    List<Enrollment> findByStatus(
            EnrollmentStatus status
    );

    List<Enrollment> findByStudentIdAndStatus(
            Long studentId,
            EnrollmentStatus status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT e
            FROM Enrollment e
            WHERE e.id = :id
            """)
    Optional<Enrollment> findByIdForUpdate(
            @Param("id") Long id
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT e
            FROM Enrollment e
            WHERE e.studentId = :studentId
            AND e.courseId = :courseId
            """)
    Optional<Enrollment> findByStudentIdAndCourseIdForUpdate(
            @Param("studentId") Long studentId,
            @Param("courseId") Long courseId
    );
}
