package com.example.fixourcampus.controller;

import com.example.fixourcampus.dto.*;
import com.example.fixourcampus.entity.User;
import com.example.fixourcampus.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public User register(
            @Valid @RequestBody RegisterRequest request
    ) {

        return authService.register(request);
    }

    @PostMapping("/auth/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest request
    ) {

        return authService.login(request);
    }

    @GetMapping("/auth/me")
    public User getCurrentUser(Authentication authentication) {

        Long userId = Long.valueOf(authentication.getName());

        return authService.getCurrentUser(userId);
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public User createAccount(
            @Valid @RequestBody CreateAccountRequest request
    ) {

        return authService.createAccount(request);
    }

    @PatchMapping("/users/{id}/initial-password")
    public User setInitialPassword(
            @PathVariable Long id,
            @Valid @RequestBody InitialPasswordRequest request
    ) {

        return authService.setInitialPassword(
                id,
                request.password()
        );
    }
}