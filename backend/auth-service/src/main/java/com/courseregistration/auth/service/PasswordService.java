package com.courseregistration.auth.service;

import com.courseregistration.auth.dto.request.ChangePasswordRequest;
import com.courseregistration.auth.entity.User;

import com.courseregistration.auth.exception.BusinessRuleException;
import com.courseregistration.auth.exception.InvalidCredentialsException;
import com.courseregistration.auth.exception.ForbiddenOperationException;

import com.courseregistration.auth.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Service
public class PasswordService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public PasswordService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void changePassword(
            Long userId,
            ChangePasswordRequest request) {

        User user = userRepository
                .findById(userId)
                .orElseThrow(() ->
                        new InvalidCredentialsException(
                                "Invalid user"
                        )
                );

        if (!user.isEnabled()) {

            throw new ForbiddenOperationException(
                    "Account is disabled"
            );
        }

        if (request.oldPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72
                || !passwordEncoder.matches(
                        request.oldPassword(),
                        user.getPasswordHash())) {

            throw new InvalidCredentialsException(
                    "Incorrect old password"
            );
        }

        String newPassword =
                request.newPassword();

        if (newPassword.isBlank()
                || newPassword.length() < 8
                || newPassword.getBytes(
                        StandardCharsets.UTF_8).length > 72) {

            throw new BusinessRuleException(
                    "Password must contain at least 8 characters "
                    + "and must not exceed 72 bytes"
            );
        }

        if (passwordEncoder.matches(
                newPassword,
                user.getPasswordHash())) {

            throw new BusinessRuleException(
                    "New password must be different from old password"
            );
        }

        user.setPasswordHash(
                passwordEncoder.encode(newPassword)
        );

        userRepository.save(user);
    }
}
