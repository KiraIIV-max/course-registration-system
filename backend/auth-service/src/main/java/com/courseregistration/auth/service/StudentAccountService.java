package com.courseregistration.auth.service;

import com.courseregistration.auth.dto.request.UpdateStudentStatusRequest;
import com.courseregistration.auth.dto.response.StudentAccountStatusResponse;

import com.courseregistration.auth.entity.Role;
import com.courseregistration.auth.entity.User;
import com.courseregistration.auth.entity.StudentProfile;

import com.courseregistration.auth.exception.ForbiddenOperationException;
import com.courseregistration.auth.exception.ResourceNotFoundException;

import com.courseregistration.auth.repository.UserRepository;
import com.courseregistration.auth.repository.StudentProfileRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentAccountService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;

    public StudentAccountService(
            UserRepository userRepository,
            StudentProfileRepository studentProfileRepository) {

        this.userRepository = userRepository;
        this.studentProfileRepository = studentProfileRepository;
    }

    // Get Student Account Status

    @Transactional(readOnly = true)
    public StudentAccountStatusResponse getStatus(
            Long adminId,
            Long studentId) {

        requireAdmin(adminId);

        StudentProfile profile =
                findStudent(studentId);

        return toResponse(profile);
    }

    // Enable or Disable Student Account

    @Transactional
    public StudentAccountStatusResponse updateStatus(
            Long adminId,
            Long studentId,
            UpdateStudentStatusRequest request) {

        requireAdmin(adminId);

        StudentProfile profile =
                findStudent(studentId);

        User user = profile.getUser();

        user.setEnabled(request.enabled());

        userRepository.saveAndFlush(user);

        return toResponse(profile);
    }

    // Validate Administrator

    private void requireAdmin(Long adminId) {

        User admin = userRepository
                .findByIdAndRole(adminId, Role.ADMIN)
                .orElseThrow(() ->
                        new ForbiddenOperationException(
                                "Administrator access required"
                        )
                );

        if (!admin.isEnabled()) {

            throw new ForbiddenOperationException(
                    "Administrator account is disabled"
            );
        }
    }

    // Find Student

    private StudentProfile findStudent(Long studentId) {

        StudentProfile profile =
                studentProfileRepository
                        .findById(studentId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Student not found with ID: "
                                        + studentId
                                )
                        );

        if (profile.getUser().getRole() != Role.STUDENT) {

            throw new ForbiddenOperationException(
                    "Only student accounts can be managed"
            );
        }

        return profile;
    }

    // Build Response

    private StudentAccountStatusResponse toResponse(
            StudentProfile profile) {

        User user = profile.getUser();

        return new StudentAccountStatusResponse(
                profile.getId(),
                user.getId(),
                user.getEmail(),
                user.isEnabled()
        );
    }
}
