package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StudentAccountStatusResponse(Long studentId, Long userId, String email, Boolean enabled) {}
