package com.courseregistration.course.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "course_seat_reservations")
public class CourseSeatReservation {

    @Id
    @Column(
            name = "reservation_id",
            nullable = false,
            updatable = false
    )
    private UUID reservationId;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "course_id",
            nullable = false,
            updatable = false
    )
    private Course course;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "status",
            nullable = false,
            length = 20
    )
    private ReservationStatus status;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private Instant createdAt;

    @Column(name = "released_at")
    private Instant releasedAt;

    public CourseSeatReservation() {
    }

    public CourseSeatReservation(
            UUID reservationId,
            Course course
    ) {
        this.reservationId = reservationId;
        this.course = course;
        this.status = ReservationStatus.RESERVED;
        this.createdAt = Instant.now();
    }

    public void release() {

        if (status == ReservationStatus.RELEASED) {
            return;
        }

        this.status = ReservationStatus.RELEASED;
        this.releasedAt = Instant.now();
    }

    public boolean isReserved() {
        return status == ReservationStatus.RESERVED;
    }

    public UUID getReservationId() {
        return reservationId;
    }

    public Course getCourse() {
        return course;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getReleasedAt() {
        return releasedAt;
    }
}
