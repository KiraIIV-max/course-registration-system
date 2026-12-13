package com.courseregistration.course.repository;

import com.courseregistration.course.entity.CourseSeatReservation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CourseSeatReservationRepository
        extends JpaRepository<CourseSeatReservation, UUID> {

    boolean existsByCourse_Id(Long courseId);

    boolean existsByCourse_IdAndStatus(Long courseId, com.courseregistration.course.entity.ReservationStatus status);
}
