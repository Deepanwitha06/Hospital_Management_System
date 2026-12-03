package com.example.hms.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link JwtService} covering token issuance, subject extraction, and validation.
 *
 * @author Deepanwitha
 */
class JwtServiceTest {

    private static final String TEST_USER_EMAIL = "admin@example.com";
    private static final String TEST_BASE64_SECRET = "MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=";
    private static final long TEST_EXPIRATION_MILLIS = 86400000L;

    private JwtService jwtService;

    @BeforeEach
    void setUpJwtService() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "encodedSecretKey", TEST_BASE64_SECRET);
        ReflectionTestUtils.setField(jwtService, "tokenValidityMillis", TEST_EXPIRATION_MILLIS);
    }

    @Test
    void shouldIssueNonEmptyToken() {
        String issuedToken = jwtService.issueAccessToken(TEST_USER_EMAIL);

        assertNotNull(issuedToken);
        assertFalse(issuedToken.isEmpty());
    }

    @Test
    void shouldExtractSubjectEmailFromToken() {
        String issuedToken = jwtService.issueAccessToken(TEST_USER_EMAIL);

        String extractedEmail = jwtService.extractSubjectEmail(issuedToken);

        assertEquals(TEST_USER_EMAIL, extractedEmail);
    }

    @Test
    void shouldValidateMatchingToken() {
        String issuedToken = jwtService.issueAccessToken(TEST_USER_EMAIL);

        assertTrue(jwtService.validateAccessToken(issuedToken, TEST_USER_EMAIL));
    }

    @Test
    void shouldRejectTokenForDifferentEmail() {
        String issuedToken = jwtService.issueAccessToken(TEST_USER_EMAIL);

        assertFalse(jwtService.validateAccessToken(issuedToken, "other@example.com"));
    }

    @Test
    void shouldRejectMalformedToken() {
        assertFalse(jwtService.validateAccessToken("invalid.token.value", TEST_USER_EMAIL));
    }
}
