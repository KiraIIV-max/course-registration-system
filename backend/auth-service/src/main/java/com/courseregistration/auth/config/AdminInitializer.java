package com.courseregistration.auth.config;

import com.courseregistration.auth.entity.Role;
import com.courseregistration.auth.entity.User;
import com.courseregistration.auth.repository.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Configuration
public class AdminInitializer {

    private static final Logger logger =
            LoggerFactory.getLogger(AdminInitializer.class);

    @Bean
    public CommandLineRunner initializeAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${admin.bootstrap.enabled:false}") boolean enabled,
            @Value("${admin.email:}") String adminEmail,
            @Value("${admin.password:}") String adminPassword) {

        return args -> {

            if (!enabled) {
                return;
            }

            String email = adminEmail.trim()
                    .toLowerCase(Locale.ROOT);

            if (email.isBlank()
                    || adminPassword.isBlank()
                    || adminPassword.length() < 12
                    || adminPassword.getBytes(
                            StandardCharsets.UTF_8).length > 72) {

                throw new IllegalStateException(
                        "Invalid admin bootstrap credentials"
                );
            }

            var existingUser =
                    userRepository.findByEmail(email);

            if (existingUser.isPresent()) {

                if (existingUser.get().getRole() != Role.ADMIN) {

                    throw new IllegalStateException(
                            "Admin email belongs to a non-admin account"
                    );
                }

                logger.info("Admin account already exists");

                return;
            }

            User admin = new User(
                    email,
                    passwordEncoder.encode(adminPassword),
                    Role.ADMIN
            );

            userRepository.save(admin);

            logger.info("Admin account created successfully");
        };
    }
}
