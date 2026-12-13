
package com.courseregistration.auth.service;

import com.courseregistration.auth.entity.User;
import com.courseregistration.auth.repository.UserRepository;
import com.courseregistration.auth.exception.ForbiddenOperationException;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountValidationService {

    private final UserRepository userRepository;

    public AccountValidationService(
            UserRepository userRepository
    ) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public void validateAccount(Jwt jwt) {

        if (jwt == null) {
            throw new ForbiddenOperationException(
                    "Account validation failed"
            );
        }

        Long userId;

        try {
            userId = Long.valueOf(jwt.getSubject());
        } catch (NumberFormatException exception) {
            throw new ForbiddenOperationException(
                    "Invalid account identifier"
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ForbiddenOperationException(
                                "Account no longer exists"
                        )
                );

        if (!user.isEnabled()) {
            throw new ForbiddenOperationException(
                    "Account is disabled"
            );
        }

        String tokenRole = jwt.getClaimAsString("role");

        if (!user.getRole().name().equals(tokenRole)) {
            throw new ForbiddenOperationException(
                    "Account permissions have changed"
            );
        }
    }
}
