package com.courseregistration.auth.service;

import com.courseregistration.auth.dto.request.CreateAdminRequest;
import com.courseregistration.auth.dto.response.UserResponse;

import com.courseregistration.auth.entity.Role;
import com.courseregistration.auth.entity.User;

import com.courseregistration.auth.exception.BusinessRuleException;
import com.courseregistration.auth.exception.DuplicateResourceException;
import com.courseregistration.auth.exception.ForbiddenOperationException;
import com.courseregistration.auth.exception.ResourceNotFoundException;

import com.courseregistration.auth.mapper.UserMapper;
import com.courseregistration.auth.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Create Admin

    @Transactional
    public UserResponse createAdmin(
            Long currentAdminId,
            CreateAdminRequest request) {

        requireAdmin(currentAdminId);

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        String password = request.password();

        if (password.isBlank()
                || password.length() < 12
                || password.getBytes(
                        StandardCharsets.UTF_8).length > 72) {

            throw new BusinessRuleException(
                    "Admin password must contain at least "
                    + "12 characters and must not exceed 72 bytes"
            );
        }

        if (userRepository.existsByEmail(email)) {

            throw new DuplicateResourceException(
                    "Email already exists"
            );
        }

        User admin = new User(
                email,
                passwordEncoder.encode(password),
                Role.ADMIN
        );

        User savedAdmin =
                userRepository.saveAndFlush(admin);

        return UserMapper.toResponse(savedAdmin);
    }

    // Get All Admins

    @Transactional(readOnly = true)
    public List<UserResponse> getAllAdmins(
            Long currentAdminId) {

        requireAdmin(currentAdminId);

        return userRepository
                .findAllByRoleOrderByIdAsc(Role.ADMIN)
                .stream()
                .map(UserMapper::toResponse)
                .toList();
    }

    // Get Admin By ID

    @Transactional(readOnly = true)
    public UserResponse getAdminById(
            Long currentAdminId,
            Long adminId) {

        requireAdmin(currentAdminId);

        return UserMapper.toResponse(
                findAdmin(adminId)
        );
    }

    // Delete Admin

    @Transactional
    public void deleteAdmin(
            Long currentAdminId,
            Long adminId) {

        requireAdmin(currentAdminId);

        if (currentAdminId.equals(adminId)) {

            throw new BusinessRuleException(
                    "Administrators cannot delete their own accounts"
            );
        }

        User admin = findAdmin(adminId);

        userRepository.delete(admin);
        userRepository.flush();
    }

    // Verify Current Administrator

    private void requireAdmin(Long adminId) {

        if (userRepository
                .findByIdAndRole(adminId, Role.ADMIN)
                .isEmpty()) {

            throw new ForbiddenOperationException(
                    "Administrator access required"
            );
        }
    }

    // Find Admin By ID

    private User findAdmin(Long adminId) {

        return userRepository
                .findByIdAndRole(adminId, Role.ADMIN)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Admin not found with ID: " + adminId
                        )
                );
    }
}
