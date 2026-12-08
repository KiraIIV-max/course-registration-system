package com.courseregistration.grade.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(
    name = "grades",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_grade_enrollment",
            columnNames = "enrollment_id"
        )
    }
)
@Check(constraints = "score >= 0 AND score <= 100")
public class Grade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
        name = "enrollment_id",
        nullable = false,
        updatable = false
    )
    private Long enrollmentId;

    @Column(
        name = "student_id",
        nullable = false,
        updatable = false
    )
    private Long studentId;

    @Column(
        name = "course_id",
        nullable = false,
        updatable = false
    )
    private Long courseId;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal score;

    @Column(
        name = "created_at",
        nullable = false,
        updatable = false
    )
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private Long version;

    protected Grade() {
    }

    public Grade(
            Long enrollmentId,
            Long studentId,
            Long courseId,
            BigDecimal score
    ) {
        if (enrollmentId == null || enrollmentId <= 0
                || studentId == null || studentId <= 0
                || courseId == null || courseId <= 0) {
            throw new IllegalArgumentException(
                "Identifiers must be positive"
            );
        }

        this.enrollmentId = enrollmentId;
        this.studentId = studentId;
        this.courseId = courseId;

        updateScore(score);
    }

    public void updateScore(BigDecimal score) {

        if (score == null
                || score.compareTo(BigDecimal.ZERO) < 0
                || score.compareTo(
                    BigDecimal.valueOf(100)
                ) > 0
                || score.stripTrailingZeros().scale() > 2) {

            throw new IllegalArgumentException(
                "Score must be between 0 and 100 "
                + "with at most two decimal places"
            );
        }

        this.score = score;
    }

    @PrePersist
    protected void onCreate() {

        Instant now = Instant.now();

        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Long getEnrollmentId() {
        return enrollmentId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public Long getCourseId() {
        return courseId;
    }

    public BigDecimal getScore() {
        return score;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Long getVersion() {
        return version;
    }
}
