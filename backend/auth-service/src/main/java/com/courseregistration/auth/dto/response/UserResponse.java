package com.courseregistration.auth.dto.response;

import com.courseregistration.auth.entity.Role;

import java.time.Instant;

public record UserResponse(

    Long id,

    String email,

    Role role,

    Instant createdAt

) {}
