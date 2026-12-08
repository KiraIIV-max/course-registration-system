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

import java.util.UUID;

@Service
public class CourseReservationService {

    private final CourseRepository courseRepository;

    private final CourseSeatReservationRepository
            reservationRepository;

    private final EntityManager entityManager;

    public CourseReservationService(
            CourseRepository courseRepository,
            CourseSeatReservationRepository reservationRepository,
            EntityManager entityManager
    ) {

        this.courseRepository = courseRepository;
        this.reservationRepository = reservationRepository;
        this.entityManager = entityManager;
    }

    // ==========================================
    // RESERVE SEAT
    // ==========================================

    @Transactional
    public CourseAvailabilityResponse reserveSeat(
            Long courseId,
            UUID reservationId
    ) {

        validateReservationId(reservationId);

        Course course = findCourseForUpdate(courseId);

        var existingReservation =
                reservationRepository.findById(reservationId);

        // Handle repeated reservation requests

        if (existingReservation.isPresent()) {

            CourseSeatReservation reservation =
                    existingReservation.get();

            validateReservationCourse(
                    reservation,
                    courseId
            );

            if (reservation.getStatus()
                    == ReservationStatus.RELEASED) {

                throw new CourseCapacityException(
                        "Released reservation cannot be reused"
                );
            }

            return CourseMapper.toAvailabilityResponse(course);
        }

        // Check available seats

        if (!course.isAvailable()) {

            throw new CourseCapacityException(
                    "No available seats for this course"
            );
        }

        // Create reservation

        CourseSeatReservation reservation =
                new CourseSeatReservation(
                        reservationId,
                        course
                );

        entityManager.persist(reservation);

        // Increase occupied seats

        course.setSeatsTaken(
                course.getSeatsTaken() + 1
        );

        courseRepository.saveAndFlush(course);

        return CourseMapper.toAvailabilityResponse(course);
    }

    // ==========================================
    // RELEASE SEAT
    // ==========================================

    @Transactional
    public CourseAvailabilityResponse releaseSeat(
            Long courseId,
            UUID reservationId
    ) {

        validateReservationId(reservationId);

        Course course = findCourseForUpdate(courseId);

        CourseSeatReservation reservation =
                reservationRepository.findById(reservationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Reservation not found: "
                                                + reservationId
                                )
                        );

        validateReservationCourse(
                reservation,
                courseId
        );

        // Handle repeated release requests

        if (reservation.getStatus()
                == ReservationStatus.RELEASED) {

            return CourseMapper.toAvailabilityResponse(course);
        }

        // Validate occupied seats

        if (course.getSeatsTaken() <= 0) {

            throw new CourseCapacityException(
                    "No occupied seats to release"
            );
        }

        // Update reservation status

        reservation.release();

        reservationRepository.save(reservation);

        // Decrease occupied seats

        course.setSeatsTaken(
                course.getSeatsTaken() - 1
        );

        courseRepository.saveAndFlush(course);

        return CourseMapper.toAvailabilityResponse(course);
    }

    // ==========================================
    // FIND COURSE WITH LOCK
    // ==========================================

    private Course findCourseForUpdate(Long courseId) {

        if (courseId == null || courseId <= 0) {

            throw new BusinessRuleException(
                    "Course ID must be greater than zero"
            );
        }

        return courseRepository.findByIdForUpdate(courseId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Course not found with ID: "
                                        + courseId
                        )
                );
    }

    // ==========================================
    // VALIDATE RESERVATION ID
    // ==========================================

    private void validateReservationId(UUID reservationId) {

        if (reservationId == null) {

            throw new BusinessRuleException(
                    "Reservation ID is required"
            );
        }
    }

    // ==========================================
    // VALIDATE RESERVATION OWNERSHIP
    // ==========================================

    private void validateReservationCourse(
            CourseSeatReservation reservation,
            Long courseId
    ) {

        if (!reservation.getCourse()
                .getId()
                .equals(courseId)) {

            throw new CourseCapacityException(
                    "Reservation belongs to another course"
            );
        }
    }
}
