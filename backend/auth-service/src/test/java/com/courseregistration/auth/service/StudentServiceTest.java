package com.courseregistration.auth.service;

import com.courseregistration.auth.dto.request.UpdateStudentProfileRequest;
import com.courseregistration.auth.dto.response.StudentProfileResponse;
import com.courseregistration.auth.entity.Role;
import com.courseregistration.auth.entity.User;
import com.courseregistration.auth.entity.StudentProfile;
import com.courseregistration.auth.exception.ResourceNotFoundException;
import com.courseregistration.auth.exception.ForbiddenOperationException;
import com.courseregistration.auth.repository.StudentProfileRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentProfileRepository studentProfileRepository;

    @InjectMocks
    private StudentService studentService;

    private User user;
    private StudentProfile profile;

    @BeforeEach
    void setUp() {

        user = new User(
                "student@university.com",
                "hashed-password",
                Role.STUDENT
        );

        profile = new StudentProfile(
                user,
                "STU001",
                "Test Student",
                "Computer Science",
                3
        );
    }

    // 1. Get All Students

    @Test
    void getAllStudents_ShouldReturnStudents() {

        when(studentProfileRepository.findAll())
                .thenReturn(List.of(profile));

        List<StudentProfileResponse> students =
                studentService.getAllStudents();

        assertEquals(1, students.size());

        assertEquals(
                "STU001",
                students.getFirst().studentNumber()
        );
    }

    // 2. Get Student By ID

    @Test
    void getStudentById_ShouldReturnStudent() {

        when(studentProfileRepository.findById(1L))
                .thenReturn(Optional.of(profile));

        StudentProfileResponse response =
                studentService.getStudentById(1L);

        assertNotNull(response);
        assertEquals("STU001", response.studentNumber());
        assertEquals("Test Student", response.fullName());
    }

    // 3. Student Not Found

    @Test
    void getStudentById_ShouldThrowException() {

        when(studentProfileRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> studentService.getStudentById(999L)
        );
    }

    // 4. Get My Profile

    @Test
    void getMyProfile_ShouldReturnProfile() {

        when(studentProfileRepository.findByUser_Id(1L))
                .thenReturn(Optional.of(profile));

        StudentProfileResponse response =
                studentService.getMyProfile(1L);

        assertEquals("STU001", response.studentNumber());

        assertEquals(
                "Computer Science",
                response.department()
        );
    }

    // 5. Update Own Name

    @Test
    void updateMyProfile_ShouldUpdateFullName() {

        UpdateStudentProfileRequest request =
                new UpdateStudentProfileRequest(
                        "Updated Student",
                        "Computer Science",
                        3
                );

        when(studentProfileRepository.findByUser_Id(1L))
                .thenReturn(Optional.of(profile));

        when(studentProfileRepository.save(any(StudentProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        StudentProfileResponse response =
                studentService.updateMyProfile(1L, request);

        assertEquals(
                "Updated Student",
                response.fullName()
        );

        assertEquals(
                "Computer Science",
                response.department()
        );

        assertEquals(3, response.academicLevel());
    }

    // 6. Student Cannot Change Department

    @Test
    void updateMyProfile_ShouldRejectDepartmentChange() {

        UpdateStudentProfileRequest request =
                new UpdateStudentProfileRequest(
                        "Updated Student",
                        "Information Systems",
                        3
                );

        when(studentProfileRepository.findByUser_Id(1L))
                .thenReturn(Optional.of(profile));

        assertThrows(
                ForbiddenOperationException.class,
                () -> studentService.updateMyProfile(1L, request)
        );

        verify(studentProfileRepository, never())
                .save(any(StudentProfile.class));
    }

    // 7. Student Cannot Change Academic Level

    @Test
    void updateMyProfile_ShouldRejectAcademicLevelChange() {

        UpdateStudentProfileRequest request =
                new UpdateStudentProfileRequest(
                        "Updated Student",
                        "Computer Science",
                        4
                );

        when(studentProfileRepository.findByUser_Id(1L))
                .thenReturn(Optional.of(profile));

        assertThrows(
                ForbiddenOperationException.class,
                () -> studentService.updateMyProfile(1L, request)
        );

        verify(studentProfileRepository, never())
                .save(any(StudentProfile.class));
    }

    // 8. Admin Updates Student

    @Test
    void updateStudentProfile_ShouldUpdateStudentDetails() {

        UpdateStudentProfileRequest request =
                new UpdateStudentProfileRequest(
                        "Updated Student",
                        "Information Systems",
                        4
                );

        when(studentProfileRepository.findById(1L))
                .thenReturn(Optional.of(profile));

        when(studentProfileRepository.save(any(StudentProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        StudentProfileResponse response =
                studentService.updateStudentProfile(1L, request);

        assertEquals("Updated Student", response.fullName());

        assertEquals(
                "Information Systems",
                response.department()
        );

        assertEquals(4, response.academicLevel());

        assertEquals("STU001", response.studentNumber());
    }
}
