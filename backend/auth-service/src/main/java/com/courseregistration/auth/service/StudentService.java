package com.courseregistration.auth.service;

import com.courseregistration.auth.dto.request.UpdateStudentProfileRequest;
import com.courseregistration.auth.dto.response.StudentProfileResponse;

import com.courseregistration.auth.entity.StudentProfile;

import com.courseregistration.auth.exception.ResourceNotFoundException;
import com.courseregistration.auth.exception.ForbiddenOperationException;

import com.courseregistration.auth.mapper.StudentProfileMapper;
import com.courseregistration.auth.repository.StudentProfileRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {

    private final StudentProfileRepository studentProfileRepository;

    public StudentService(
            StudentProfileRepository studentProfileRepository) {

        this.studentProfileRepository =
                studentProfileRepository;
    }

    // Get All Students - ADMIN

    @Transactional(readOnly = true)
    public List<StudentProfileResponse> getAllStudents() {

        return studentProfileRepository.findAll()
                .stream()
                .map(StudentProfileMapper::toResponse)
                .toList();
    }

    // Get Student By ID - ADMIN

    @Transactional(readOnly = true)
    public StudentProfileResponse getStudentById(
            Long studentId) {

        StudentProfile profile =
                findById(studentId);

        return StudentProfileMapper.toResponse(profile);
    }

    // Get My Profile - STUDENT

    @Transactional(readOnly = true)
    public StudentProfileResponse getMyProfile(
            Long userId) {

        StudentProfile profile =
                findByUserId(userId);

        requireEnabled(profile);

        return StudentProfileMapper.toResponse(profile);
    }

    // Update My Profile - STUDENT

    @Transactional
    public StudentProfileResponse updateMyProfile(
            Long userId,
            UpdateStudentProfileRequest request) {

        StudentProfile profile =
                findByUserId(userId);

        requireEnabled(profile);

        if (!profile.getDepartment()
                .equals(request.department().trim())
                || !profile.getAcademicLevel()
                .equals(request.academicLevel())) {

            throw new ForbiddenOperationException(
                    "Students cannot change department or academic level"
            );
        }

        profile.setFullName(
                request.fullName().trim()
        );

        StudentProfile updatedProfile =
                studentProfileRepository.save(profile);

        return StudentProfileMapper.toResponse(
                updatedProfile
        );
    }

    // Update Student - ADMIN

    @Transactional
    public StudentProfileResponse updateStudentProfile(
            Long studentId,
            UpdateStudentProfileRequest request) {

        StudentProfile profile =
                findById(studentId);

        profile.setFullName(
                request.fullName().trim()
        );

        profile.setDepartment(
                request.department().trim()
        );

        profile.setAcademicLevel(
                request.academicLevel()
        );

        StudentProfile updatedProfile =
                studentProfileRepository.save(profile);

        return StudentProfileMapper.toResponse(
                updatedProfile
        );
    }

    // Check Student Account Status

    private void requireEnabled(
            StudentProfile profile) {

        if (!profile.getUser().isEnabled()) {

            throw new ForbiddenOperationException(
                    "Student account is disabled"
            );
        }
    }

    // Find Student By Profile ID

    private StudentProfile findById(Long studentId) {

        return studentProfileRepository
                .findById(studentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Student not found with ID: "
                                + studentId
                        )
                );
    }

    // Find Student By User ID

    private StudentProfile findByUserId(Long userId) {

        return studentProfileRepository
                .findByUser_Id(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Student profile not found"
                        )
                );
    }
}
