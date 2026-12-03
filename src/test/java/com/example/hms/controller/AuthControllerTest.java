package com.example.hms.controller;

import com.example.hms.dto.AuthRequest;
import com.example.hms.dto.AuthResponse;
import com.example.hms.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link AuthController} verifying HTTP status codes, response payloads,
 * and service delegation for registration and login routes.
 *
 * @author Deepanwitha
 */
@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @Test
    void shouldReturnCreatedStatusOnUserRegistration() {
        AuthRequest registrationRequest = new AuthRequest("Admin User", "admin@example.com", "Admin@123");

        when(authService.registerAccount(registrationRequest))
                .thenReturn("User registered successfully");

        ResponseEntity<String> httpResponse = authController.handleUserRegistration(registrationRequest);

        assertEquals(HttpStatus.CREATED, httpResponse.getStatusCode());
        assertEquals("User registered successfully", httpResponse.getBody());

        verify(authService, times(1)).registerAccount(registrationRequest);
    }

    @Test
    void shouldReturnJwtTokenOnUserLogin() {
        AuthRequest loginRequest = new AuthRequest(null, "admin@example.com", "Admin@123");
        AuthResponse expectedTokenPayload = new AuthResponse("mock-jwt-token");

        when(authService.authenticateUser(loginRequest)).thenReturn(expectedTokenPayload);

        ResponseEntity<AuthResponse> httpResponse = authController.handleUserLogin(loginRequest);

        assertEquals(HttpStatus.OK, httpResponse.getStatusCode());
        assertNotNull(httpResponse.getBody());
        assertEquals("mock-jwt-token", httpResponse.getBody().getToken());

        verify(authService, times(1)).authenticateUser(loginRequest);
    }
}
