package com.example.hms.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests verifying bean creation in {@link SecurityConfig}.
 *
 * @author Deepanwitha
 */
class SecurityConfigTest {

    @Test
    void shouldCreateBCryptPasswordEncoderBean() {
        JwtAuthenticationFilter mockedFilter = mock(JwtAuthenticationFilter.class);
        SecurityConfig securityConfig = new SecurityConfig(mockedFilter);

        PasswordEncoder encoder = securityConfig.passwordEncoder();

        assertNotNull(encoder);
        assertTrue(encoder.matches("Admin@123", encoder.encode("Admin@123")));
    }

    @Test
    void shouldCreateSecurityFilterChainBean() throws Exception {
        JwtAuthenticationFilter mockedFilter = mock(JwtAuthenticationFilter.class);
        SecurityConfig securityConfig = new SecurityConfig(mockedFilter);
        HttpSecurity mockedHttpSecurity = mock(HttpSecurity.class, RETURNS_DEEP_STUBS);

        SecurityFilterChain filterChain = securityConfig.securityFilterChain(mockedHttpSecurity);

        assertNotNull(filterChain);
    }
}
