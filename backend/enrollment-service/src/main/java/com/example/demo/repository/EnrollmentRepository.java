package com.example.demo.repository;

import com.example.demo.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    Optional<Enrollment> findByStudentIdAndCourse_Id(Long studentId, Long courseId);

    boolean existsByStudentIdAndCourse_Id(Long studentId, Long courseId);
}
