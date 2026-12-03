package com.example.hms.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link AuthResponse} verifying constructors, accessors, and token storage behavior.
 *
 * @author Deepanwitha
 */
class AuthResponseTest {

    @Test
    void shouldCreateAuthResponseWithNoArgsConstructor() {
        AuthResponse authResponse = new AuthResponse();

        assertNull(authResponse.getToken());
    }

    @Test
    void shouldCreateAuthResponseWithParameterizedConstructor() {
        AuthResponse authResponse = new AuthResponse("sample-jwt-token");

        assertEquals("sample-jwt-token", authResponse.getToken());
    }

    @Test
    void shouldSetAndGetToken() {
        AuthResponse authResponse = new AuthResponse();
        authResponse.setToken("new-jwt-token");

        assertEquals("new-jwt-token", authResponse.getToken());
    }

    @Test
    void shouldUpdateExistingToken() {
        AuthResponse authResponse = new AuthResponse("initial-token");
        authResponse.setToken("refreshed-token");

        assertEquals("refreshed-token", authResponse.getToken());
    }

    @Test
    void shouldAllowSettingTokenToNull() {
        AuthResponse authResponse = new AuthResponse("active-token");
        authResponse.setToken(null);

        assertNull(authResponse.getToken());
    }

    @Test
    void shouldAcceptEmptyTokenString() {
        AuthResponse authResponse = new AuthResponse("");

        assertEquals("", authResponse.getToken());
        assertTrue(authResponse.getToken().isEmpty());
    }

    @Test
    void shouldStoreRealisticJwtFormatToken() {
        String sampleJwtToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ1c2VyQGV4YW1wbGUuY29tIn0.signature123";
        AuthResponse authResponse = new AuthResponse(sampleJwtToken);

        assertEquals(sampleJwtToken, authResponse.getToken());
        assertEquals(3, authResponse.getToken().split("\\.").length);
    }
}
