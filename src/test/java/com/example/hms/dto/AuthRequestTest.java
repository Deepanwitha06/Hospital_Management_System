package com.example.hms.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link AuthRequest} covering constructors, accessors, and Jakarta validation rules.
 *
 * @author Deepanwitha
 */
class AuthRequestTest {

    private static Validator beanValidator;

    @BeforeAll
    static void initializeValidator() {
        ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory();
        beanValidator = validatorFactory.getValidator();
    }

    @Test
    void shouldCreateAuthRequestWithParameterizedConstructor() {
        AuthRequest authRequest = new AuthRequest("Deepanwitha", "deepanwitha@example.com", "Secret@123");

        assertEquals("Deepanwitha", authRequest.getName());
        assertEquals("deepanwitha@example.com", authRequest.getEmail());
        assertEquals("Secret@123", authRequest.getPassword());
    }

    @Test
    void shouldSetAndGetFieldsUsingNoArgsConstructor() {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setName("Admin User");
        authRequest.setEmail("admin@example.com");
        authRequest.setPassword("Admin@123");

        assertEquals("Admin User", authRequest.getName());
        assertEquals("admin@example.com", authRequest.getEmail());
        assertEquals("Admin@123", authRequest.getPassword());
    }

    @Test
    void shouldPassValidationForValidAuthRequest() {
        AuthRequest authRequest = new AuthRequest("Rahul Kumar", "rahul@example.com", "Pass@123");

        Set<ConstraintViolation<AuthRequest>> violations = beanValidator.validate(authRequest);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldPassValidationWhenNameIsNull() {
        AuthRequest loginPayload = new AuthRequest(null, "login@example.com", "Login@123");

        Set<ConstraintViolation<AuthRequest>> violations = beanValidator.validate(loginPayload);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldFailValidationWhenEmailIsBlank() {
        AuthRequest authRequest = new AuthRequest("Test User", "   ", "Pass@123");

        Set<ConstraintViolation<AuthRequest>> violations = beanValidator.validate(authRequest);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(violation -> violation.getMessage().equals("Email is required")));
    }

    @Test
    void shouldFailValidationWhenEmailIsInvalid() {
        AuthRequest authRequest = new AuthRequest("Test User", "invalid-email-format", "Pass@123");

        Set<ConstraintViolation<AuthRequest>> violations = beanValidator.validate(authRequest);

        assertEquals(1, violations.size());
        assertEquals("Enter a valid email address", violations.iterator().next().getMessage());
    }

    @Test
    void shouldFailValidationWhenPasswordIsBlank() {
        AuthRequest authRequest = new AuthRequest("Test User", "user@example.com", "");

        Set<ConstraintViolation<AuthRequest>> violations = beanValidator.validate(authRequest);

        assertEquals(1, violations.size());
        assertEquals("Password is required", violations.iterator().next().getMessage());
    }
}
