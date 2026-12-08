package com.courseregistration.auth.service;

import com.courseregistration.auth.dto.request.LoginRequest;
import com.courseregistration.auth.dto.request.RegisterRequest;
import com.courseregistration.auth.dto.response.AuthResponse;
import com.courseregistration.auth.entity.Role;
import com.courseregistration.auth.entity.User;
import com.courseregistration.auth.entity.StudentProfile;
import com.courseregistration.auth.exception.BusinessRuleException;
import com.courseregistration.auth.exception.DuplicateResourceException;
import com.courseregistration.auth.exception.InvalidCredentialsException;
import com.courseregistration.auth.repository.UserRepository;
import com.courseregistration.auth.repository.StudentProfileRepository;
import com.courseregistration.auth.security.JwtService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private StudentProfileRepository studentProfileRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private User user;

    @BeforeEach
    void setUp() {

        registerRequest = new RegisterRequest(
                "student@university.com",
                "Student@123",
                "STU001",
                "Test Student",
                "Computer Science",
                3
        );

        user = new User(
                "student@university.com",
                "hashed-password",
                Role.STUDENT
        );
    }

    // 1. Successful Registration

    @Test
    void register_ShouldCreateStudentSuccessfully() {

        when(userRepository.existsByEmail(anyString()))
                .thenReturn(false);

        when(studentProfileRepository
                .existsByStudentNumber(anyString()))
                .thenReturn(false);

        when(passwordEncoder.encode("Student@123"))
                .thenReturn("hashed-password");

        when(userRepository.save(any(User.class)))
                .thenReturn(user);

        when(jwtService.generateToken(user))
                .thenReturn("mock-jwt-token");

        when(jwtService.getExpiration())
                .thenReturn(3600L);

        AuthResponse response =
                authService.register(registerRequest);

        assertNotNull(response);
        assertEquals("mock-jwt-token", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(3600L, response.expiresIn());
        assertEquals(Role.STUDENT, response.user().role());

        verify(userRepository).save(any(User.class));

        verify(studentProfileRepository)
                .saveAndFlush(any(StudentProfile.class));
    }

    // 2. Duplicate Email

    @Test
    void register_ShouldRejectDuplicateEmail() {

        when(userRepository.existsByEmail(anyString()))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> authService.register(registerRequest)
        );

        verify(userRepository, never())
                .save(any(User.class));
    }

    // 3. Duplicate Student Number

    @Test
    void register_ShouldRejectDuplicateStudentNumber() {

        when(userRepository.existsByEmail(anyString()))
                .thenReturn(false);

        when(studentProfileRepository
                .existsByStudentNumber(anyString()))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> authService.register(registerRequest)
        );

        verify(userRepository, never())
                .save(any(User.class));
    }

    // 4. Short Password

    @Test
    void register_ShouldRejectShortPassword() {

        RegisterRequest invalidRequest = new RegisterRequest(
                "student@university.com",
                "123",
                "STU001",
                "Test Student",
                "Computer Science",
                3
        );

        assertThrows(
                BusinessRuleException.class,
                () -> authService.register(invalidRequest)
        );
    }

    // 5. Password Exceeding BCrypt Limit

    @Test
    void register_ShouldRejectLongPassword() {

        RegisterRequest invalidRequest = new RegisterRequest(
                "student@university.com",
                "A".repeat(73),
                "STU001",
                "Test Student",
                "Computer Science",
                3
        );

        assertThrows(
                BusinessRuleException.class,
                () -> authService.register(invalidRequest)
        );
    }

    // 6. Successful Login

    @Test
    void login_ShouldReturnTokenSuccessfully() {

        LoginRequest request = new LoginRequest(
                "student@university.com",
                "Student@123"
        );

        when(userRepository.findByEmail(request.email()))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                request.password(),
                user.getPasswordHash()))
                .thenReturn(true);

        when(jwtService.generateToken(user))
                .thenReturn("mock-jwt-token");

        when(jwtService.getExpiration())
                .thenReturn(3600L);

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("mock-jwt-token", response.accessToken());
        assertEquals(Role.STUDENT, response.user().role());
    }

    // 7. Wrong Password

    @Test
    void login_ShouldRejectWrongPassword() {

        LoginRequest request = new LoginRequest(
                "student@university.com",
                "WrongPassword"
        );

        when(userRepository.findByEmail(request.email()))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                request.password(),
                user.getPasswordHash()))
                .thenReturn(false);

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.login(request)
        );

        verifyNoInteractions(jwtService);
    }

    // 8. User Not Found

    @Test
    void login_ShouldRejectUnknownUser() {

        LoginRequest request = new LoginRequest(
                "unknown@university.com",
                "Student@123"
        );

        when(userRepository.findByEmail(request.email()))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.login(request)
        );

        verifyNoInteractions(jwtService);
    }
}
