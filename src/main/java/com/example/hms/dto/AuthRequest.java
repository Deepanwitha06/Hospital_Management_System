package com.example.hms.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for user registration and authentication endpoints.
 * The {@code name} field is optional at the bean-validation level so the same
 * contract supports both registration and login payloads.
 *
 * @author Deepanwitha
 */
public class AuthRequest {

    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    public AuthRequest() {
    }

    public AuthRequest(String fullName, String emailAddress, String rawPassword) {
        this.name = fullName;
        this.email = emailAddress;
        this.password = rawPassword;
    }

    public String getName() {
        return name;
    }

    public void setName(String fullName) {
        this.name = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String emailAddress) {
        this.email = emailAddress;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String rawPassword) {
        this.password = rawPassword;
    }
}
