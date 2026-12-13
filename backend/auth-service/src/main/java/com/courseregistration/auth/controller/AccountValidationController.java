
package com.courseregistration.auth.controller;

import com.courseregistration.auth.service.AccountValidationService;

import io.swagger.v3.oas.annotations.Hidden;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Hidden
@RestController
@RequestMapping("/internal/auth")
public class AccountValidationController {

    private final AccountValidationService accountValidationService;

    public AccountValidationController(
            AccountValidationService accountValidationService
    ) {
        this.accountValidationService = accountValidationService;
    }

    @GetMapping("/validate-account")
    public ResponseEntity<Void> validateAccount(
            @AuthenticationPrincipal Jwt jwt
    ) {

        accountValidationService.validateAccount(jwt);

        return ResponseEntity.noContent().build();
    }
}
