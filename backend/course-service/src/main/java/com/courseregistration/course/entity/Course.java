package com.courseregistration.course.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "courses")
@Check(constraints = """
        credit_hours > 0
        AND capacity > 0
        AND seats_taken >= 0
        AND seats_taken <= capacity
        """)
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_code",
            nullable = false,
            unique = true,
            length = 20)
    private String courseCode;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "credit_hours", nullable = false)
    private Integer creditHours;

    @Column(nullable = false)
    private Integer capacity;

    @Column(name = "seats_taken", nullable = false)
    private Integer seatsTaken = 0;

    @Column(name = "instructor_name", length = 120)
    private String instructorName;

    @Column(length = 30)
    private String semester;

    public Course() {
    }

    public Course(
            String courseCode,
            String title,
            String description,
            Integer creditHours,
            Integer capacity,
            String instructorName,
            String semester
    ) {
        this.courseCode = courseCode;
        this.title = title;
        this.description = description;
        this.creditHours = creditHours;
        this.capacity = capacity;
        this.seatsTaken = 0;
        this.instructorName = instructorName;
        this.semester = semester;
    }

    public Long getId() {
        return id;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getCreditHours() {
        return creditHours;
    }

    public void setCreditHours(Integer creditHours) {
        this.creditHours = creditHours;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public Integer getSeatsTaken() {
        return seatsTaken;
    }

    public void setSeatsTaken(Integer seatsTaken) {
        this.seatsTaken = seatsTaken;
    }

    public String getInstructorName() {
        return instructorName;
    }

    public void setInstructorName(String instructorName) {
        this.instructorName = instructorName;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public int getAvailableSeats() {
        return capacity - seatsTaken;
    }

    public boolean isAvailable() {
        return seatsTaken < capacity;
    }
}