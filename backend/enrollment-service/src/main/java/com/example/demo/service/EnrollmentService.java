package com.example.demo.service;

import com.example.demo.entity.Course;
import com.example.demo.entity.Enrollment;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.EnrollmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;

    public EnrollmentService(
            EnrollmentRepository enrollmentRepository,
            CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
    }

    @Transactional
    public EnrollmentResult enroll(Long studentId, Long courseId) {
        if (enrollmentRepository.existsByStudentIdAndCourse_Id(studentId, courseId)) {
            return EnrollmentResult.CONFLICT;
        }

        var course = courseRepository.findByIdForUpdate(courseId);
        if (course.isEmpty()) {
            return EnrollmentResult.COURSE_NOT_FOUND;
        }

        Course selectedCourse = course.get();
        if (!selectedCourse.isAvailable()) {
            return EnrollmentResult.CONFLICT;
        }

        enrollmentRepository.save(new Enrollment(studentId, selectedCourse));
        selectedCourse.setSeatsTaken(selectedCourse.getSeatsTaken() + 1);
        courseRepository.save(selectedCourse);
        return EnrollmentResult.SUCCESS;
    }

    @Transactional
    public EnrollmentResult withdraw(Long studentId, Long courseId) {
        var enrollment = enrollmentRepository.findByStudentIdAndCourse_Id(studentId, courseId);
        if (enrollment.isEmpty()) {
            return EnrollmentResult.NOT_FOUND;
        }

        Course course = enrollment.get().getCourse();
        enrollmentRepository.delete(enrollment.get());

        if (course.getSeatsTaken() > 0) {
            course.setSeatsTaken(course.getSeatsTaken() - 1);
            courseRepository.save(course);
        }

        return EnrollmentResult.WITHDRAWN;
    }

    public enum EnrollmentResult {
        SUCCESS,
        WITHDRAWN,
        CONFLICT,
        COURSE_NOT_FOUND,
        NOT_FOUND
    }
}
