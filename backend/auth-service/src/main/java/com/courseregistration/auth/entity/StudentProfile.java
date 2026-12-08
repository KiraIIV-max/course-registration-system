package com.courseregistration.auth.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "student_profiles")
@Check(constraints = "academic_level > 0")
public class StudentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "user_id",
        nullable = false,
        unique = true
    )
    private User user;

    @Column(
        name = "student_number",
        nullable = false,
        unique = true,
        length = 30
    )
    private String studentNumber;

    @Column(
        name = "full_name",
        nullable = false,
        length = 120
    )
    private String fullName;

    @Column(
        name = "department",
        nullable = false,
        length = 100
    )
    private String department;

    @Column(
        name = "academic_level",
        nullable = false
    )
    private Integer academicLevel;

    public StudentProfile() {
    }

    public StudentProfile(
            User user,
            String studentNumber,
            String fullName,
            String department,
            Integer academicLevel
    ) {
        this.user = user;
        this.studentNumber = studentNumber;
        this.fullName = fullName;
        this.department = department;
        this.academicLevel = academicLevel;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getStudentNumber() {
        return studentNumber;
    }

    public void setStudentNumber(String studentNumber) {
        this.studentNumber = studentNumber;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Integer getAcademicLevel() {
        return academicLevel;
    }

    public void setAcademicLevel(Integer academicLevel) {
        this.academicLevel = academicLevel;
    }
}
