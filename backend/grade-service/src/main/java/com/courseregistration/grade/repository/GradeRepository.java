package com.courseregistration.grade.repository;

import com.courseregistration.grade.entity.Grade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GradeRepository
        extends JpaRepository<Grade, Long> {

    boolean existsByEnrollmentId(Long enrollmentId);

    Optional<Grade> findByEnrollmentId(Long enrollmentId);

    List<Grade> findByStudentId(Long studentId);

    List<Grade> findByCourseId(Long courseId);
}
