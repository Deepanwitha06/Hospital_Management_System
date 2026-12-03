package com.example.hms.controller;

import com.example.hms.dto.AuthRequest;
import com.example.hms.dto.AuthResponse;
import com.example.hms.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing public authentication endpoints for user registration
 * and JWT-based login under {@code /api/auth}.
 *
 * @author Deepanwitha
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Registers a new user account with the default {@code USER} role.
     *
     * @param registrationRequest validated registration payload
     * @return {@code 201 Created} with a confirmation message
     */
    @PostMapping("/register")
    public ResponseEntity<String> handleUserRegistration(
            @Valid @RequestBody AuthRequest registrationRequest) {
        String registrationMessage = authService.registerAccount(registrationRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(registrationMessage);
    }

    /**
     * Authenticates an existing user and returns a signed JWT access token.
     *
     * @param loginRequest validated login credentials
     * @return {@code 200 OK} containing the issued {@link AuthResponse}
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> handleUserLogin(
            @Valid @RequestBody AuthRequest loginRequest) {
        AuthResponse authResponse = authService.authenticateUser(loginRequest);
        return ResponseEntity.ok(authResponse);
    }
}
