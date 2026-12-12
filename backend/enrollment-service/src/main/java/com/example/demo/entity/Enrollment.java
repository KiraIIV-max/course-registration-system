package com.example.demo.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "enrollments", uniqueConstraints = {
    @UniqueConstraint(name = "uk_enrollment_student_course", columnNames = {"student_id", "course_id"}),
    @UniqueConstraint(name = "uk_enrollment_reservation", columnNames = "reservation_id")
})
public class Enrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false, updatable = false)
    private Long studentId;

    @Column(name = "course_id", nullable = false, updatable = false)
    private Long courseId;

    @Column(name = "reservation_id", nullable = false, updatable = false)
    private UUID reservationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private EnrollmentStatus status;

    @Column(name = "enrolled_at")
    private Instant enrolledAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Version
    private Long version;

    public Enrollment() {}

    public Enrollment(Long studentId, Long courseId) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.reservationId = UUID.randomUUID();
        this.status = EnrollmentStatus.PENDING;
        this.createdAt = Instant.now();
    }

    public static Enrollment requested(Long studentId, Long courseId) {
        Enrollment enrollment = new Enrollment(studentId, courseId);
        enrollment.status = EnrollmentStatus.REQUESTED;
        return enrollment;
    }

    @PrePersist
    protected void prePersist() {
        if (createdAt == null) createdAt = Instant.now();
        if (reservationId == null) reservationId = UUID.randomUUID();
        if (status == null) status = EnrollmentStatus.PENDING;
    }

    public void requestAgain() {
        if (status != EnrollmentStatus.REJECTED) {
            throw new IllegalStateException("Only rejected requests may be submitted again");
        }
        status = EnrollmentStatus.REQUESTED;
    }

    public void beginApproval() {
        if (status != EnrollmentStatus.REQUESTED) {
            throw new IllegalStateException("Only requested enrollments may be approved");
        }
        status = EnrollmentStatus.PENDING;
    }

    public void reject() {
        if (status != EnrollmentStatus.REQUESTED) {
            throw new IllegalStateException("Only requested enrollments may be rejected");
        }
        status = EnrollmentStatus.REJECTED;
    }

    public void confirmEnrollment() {
        if (status != EnrollmentStatus.PENDING) {
            throw new IllegalStateException("Only pending enrollments can be confirmed");
        }
        status = EnrollmentStatus.ENROLLED;
        enrolledAt = Instant.now();
    }

    public void startWithdrawal() {
        if (status == EnrollmentStatus.WITHDRAWING) return;
        if (status != EnrollmentStatus.ENROLLED) {
            throw new IllegalStateException("Only confirmed enrollments can be withdrawn");
        }
        status = EnrollmentStatus.WITHDRAWING;
    }

    public Long getId() { return id; }
    public Long getStudentId() { return studentId; }
    public Long getCourseId() { return courseId; }
    public UUID getReservationId() { return reservationId; }
    public EnrollmentStatus getStatus() { return status; }
    public Instant getEnrolledAt() { return enrolledAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Long getVersion() { return version; }
}
