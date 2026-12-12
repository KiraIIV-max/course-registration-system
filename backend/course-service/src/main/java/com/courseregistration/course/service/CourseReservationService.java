package com.courseregistration.course.service;

import com.courseregistration.course.dto.response.CourseAvailabilityResponse;
import com.courseregistration.course.entity.Course;
import com.courseregistration.course.entity.CourseSeatReservation;
import com.courseregistration.course.entity.ReservationStatus;
import com.courseregistration.course.exception.BusinessRuleException;
import com.courseregistration.course.exception.CourseCapacityException;
import com.courseregistration.course.exception.ResourceNotFoundException;
import com.courseregistration.course.mapper.CourseMapper;
import com.courseregistration.course.repository.CourseRepository;
import com.courseregistration.course.repository.CourseSeatReservationRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

@Service
public class CourseReservationService {
    private static final ZoneId UNIVERSITY_ZONE = ZoneId.of("Africa/Cairo");
    private final CourseRepository courseRepository;
    private final CourseSeatReservationRepository reservationRepository;
    private final EntityManager entityManager;

    public CourseReservationService(CourseRepository courseRepository,
            CourseSeatReservationRepository reservationRepository, EntityManager entityManager) {
        this.courseRepository = courseRepository;
        this.reservationRepository = reservationRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public CourseAvailabilityResponse reserveSeat(Long courseId, UUID reservationId) {
        validateReservationId(reservationId);
        Course course = findCourseForUpdate(courseId);
        var existing = reservationRepository.findById(reservationId);
        if (existing.isPresent()) {
            CourseSeatReservation reservation = existing.get();
            validateReservationCourse(reservation, courseId);
            if (reservation.getStatus() == ReservationStatus.RELEASED) {
                throw new CourseCapacityException("Released reservation cannot be reused");
            }
            // Idempotent recovery must work even after the registration window closes.
            return CourseMapper.toAvailabilityResponse(course);
        }
        if (!course.isRegistrationOpen(LocalDateTime.now(UNIVERSITY_ZONE))) {
            throw new CourseCapacityException("Course registration period is closed");
        }
        if (!course.isAvailable()) throw new CourseCapacityException("No available seats for this course");
        CourseSeatReservation reservation = new CourseSeatReservation(reservationId, course);
        entityManager.persist(reservation);
        course.setSeatsTaken(course.getSeatsTaken() + 1);
        courseRepository.saveAndFlush(course);
        return CourseMapper.toAvailabilityResponse(course);
    }

    @Transactional
    public CourseAvailabilityResponse releaseSeat(Long courseId, UUID reservationId) {
        validateReservationId(reservationId);
        Course course = findCourseForUpdate(courseId);
        CourseSeatReservation reservation = reservationRepository.findById(reservationId)
            .orElseThrow(() -> new ResourceNotFoundException("Reservation not found: " + reservationId));
        validateReservationCourse(reservation, courseId);
        if (reservation.getStatus() == ReservationStatus.RELEASED) return CourseMapper.toAvailabilityResponse(course);
        if (course.getSeatsTaken() <= 0) throw new CourseCapacityException("No occupied seats to release");
        reservation.release();
        reservationRepository.save(reservation);
        course.setSeatsTaken(course.getSeatsTaken() - 1);
        courseRepository.saveAndFlush(course);
        return CourseMapper.toAvailabilityResponse(course);
    }

    private Course findCourseForUpdate(Long courseId) {
        if (courseId == null || courseId <= 0) throw new BusinessRuleException("Course ID must be greater than zero");
        return courseRepository.findByIdForUpdate(courseId)
            .orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + courseId));
    }

    private void validateReservationId(UUID reservationId) {
        if (reservationId == null) throw new BusinessRuleException("Reservation ID is required");
    }

    private void validateReservationCourse(CourseSeatReservation reservation, Long courseId) {
        if (!reservation.getCourse().getId().equals(courseId)) throw new CourseCapacityException("Reservation belongs to another course");
    }
}
