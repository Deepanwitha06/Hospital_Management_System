package com.example.hms.service;

import com.example.hms.config.JwtService;
import com.example.hms.dto.AuthRequest;
import com.example.hms.dto.AuthResponse;
import com.example.hms.entity.Role;
import com.example.hms.entity.User;
import com.example.hms.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link AuthService} covering registration, duplicate detection,
 * password verification, and JWT issuance.
 *
 * @author Deepanwitha
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private AuthRequest sampleAuthRequest;
    private User sampleUserEntity;

    @BeforeEach
    void setUpFixtures() {
        sampleAuthRequest = new AuthRequest("Admin User", "admin@example.com", "Admin@123");

        sampleUserEntity = User.builder()
                .id(1L)
                .name("Admin User")
                .email("admin@example.com")
                .password("encodedPassword")
                .role(Role.USER)
                .build();
    }

    @Test
    void shouldRegisterNewUserAccount() {
        when(userRepository.existsByEmail("admin@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Admin@123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(sampleUserEntity);

        String confirmationMessage = authService.registerAccount(sampleAuthRequest);

        assertEquals("User registered successfully", confirmationMessage);

        ArgumentCaptor<User> savedUserCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(savedUserCaptor.capture());

        User persistedUser = savedUserCaptor.getValue();
        assertEquals("Admin User", persistedUser.getName());
        assertEquals("admin@example.com", persistedUser.getEmail());
        assertEquals("encodedPassword", persistedUser.getPassword());
        assertEquals(Role.USER, persistedUser.getRole());
    }

    @Test
    void shouldRejectDuplicateEmailRegistration() {
        when(userRepository.existsByEmail("admin@example.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> authService.registerAccount(sampleAuthRequest));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldAuthenticateUserAndReturnJwtToken() {
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(sampleUserEntity));
        when(passwordEncoder.matches("Admin@123", "encodedPassword")).thenReturn(true);
        when(jwtService.issueAccessToken("admin@example.com")).thenReturn("mock-jwt-token");

        AuthResponse authResponse = authService.authenticateUser(sampleAuthRequest);

        assertNotNull(authResponse);
        assertEquals("mock-jwt-token", authResponse.getToken());

        verify(jwtService).issueAccessToken("admin@example.com");
    }

    @Test
    void shouldRejectUnknownEmailDuringLogin() {
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> authService.authenticateUser(sampleAuthRequest));

        verify(jwtService, never()).issueAccessToken(anyString());
    }

    @Test
    void shouldRejectIncorrectPasswordDuringLogin() {
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(sampleUserEntity));
        when(passwordEncoder.matches("Admin@123", "encodedPassword")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> authService.authenticateUser(sampleAuthRequest));

        verify(jwtService, never()).issueAccessToken(anyString());
    }
}
