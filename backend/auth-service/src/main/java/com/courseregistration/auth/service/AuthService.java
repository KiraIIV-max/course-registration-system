package com.courseregistration.auth.service;

import com.courseregistration.auth.dto.request.LoginRequest;
import com.courseregistration.auth.dto.request.RegisterRequest;

import com.courseregistration.auth.dto.response.AuthResponse;
import com.courseregistration.auth.dto.response.StudentProfileResponse;

import com.courseregistration.auth.entity.Role;
import com.courseregistration.auth.entity.User;
import com.courseregistration.auth.entity.StudentProfile;

import com.courseregistration.auth.exception.BusinessRuleException;
import com.courseregistration.auth.exception.DuplicateResourceException;
import com.courseregistration.auth.exception.InvalidCredentialsException;
import com.courseregistration.auth.exception.ForbiddenOperationException;

import com.courseregistration.auth.mapper.UserMapper;
import com.courseregistration.auth.mapper.StudentProfileMapper;

import com.courseregistration.auth.repository.UserRepository;
import com.courseregistration.auth.repository.StudentProfileRepository;

import com.courseregistration.auth.security.JwtService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            StudentProfileRepository studentProfileRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Public Student Registration

    @Transactional
    public AuthResponse register(RegisterRequest request) {

        StudentProfile profile =
                createStudentAccount(request);

        return buildAuthResponse(profile.getUser());
    }

    // Admin Creates Student

    @Transactional
    public StudentProfileResponse createStudentByAdmin(
            Long adminId,
            RegisterRequest request) {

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

        StudentProfile profile =
                createStudentAccount(request);

        return StudentProfileMapper.toResponse(profile);
    }

    // Shared Student Creation Logic

    private StudentProfile createStudentAccount(
            RegisterRequest request) {

        String email =
                normalizeEmail(request.email());

        String studentNumber =
                request.studentNumber().trim();

        validatePassword(request.password());

        if (userRepository.existsByEmail(email)) {

            throw new DuplicateResourceException(
                    "Email already exists"
            );
        }

        if (studentProfileRepository
                .existsByStudentNumber(studentNumber)) {

            throw new DuplicateResourceException(
                    "Student number already exists"
            );
        }

        String passwordHash =
                passwordEncoder.encode(request.password());

        User user = new User(
                email,
                passwordHash,
                Role.STUDENT
        );

        User savedUser =
                userRepository.save(user);

        StudentProfile profile = new StudentProfile(
                savedUser,
                studentNumber,
                request.fullName().trim(),
                request.department().trim(),
                request.academicLevel()
        );

        return studentProfileRepository
                .saveAndFlush(profile);
    }

    // Login

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        String email =
                normalizeEmail(request.email());

        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new InvalidCredentialsException(
                    "Invalid email or password"
            );
        }

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new InvalidCredentialsException(
                                "Invalid email or password"
                        )
                );

        if (!user.isEnabled()) {

            throw new InvalidCredentialsException(
                    "Invalid email or password"
            );
        }

        if (!passwordEncoder.matches(
                request.password(),
                user.getPasswordHash())) {

            throw new InvalidCredentialsException(
                    "Invalid email or password"
            );
        }

        return buildAuthResponse(user);
    }

    // Build Authentication Response

    private AuthResponse buildAuthResponse(User user) {

        String token =
                jwtService.generateToken(user);

        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpiration(),
                UserMapper.toResponse(user)
        );
    }

    // Normalize Email

    private String normalizeEmail(String email) {

        return email.trim()
                .toLowerCase(Locale.ROOT);
    }

    // Password Validation

    private void validatePassword(String password) {

        if (password == null
                || password.isBlank()
                || password.length() < 8) {

            throw new BusinessRuleException(
                    "Password must contain at least 8 characters"
            );
        }

        if (password.getBytes(
                StandardCharsets.UTF_8).length > 72) {

            throw new BusinessRuleException(
                    "Password must not exceed 72 bytes"
            );
        }
    }
}
