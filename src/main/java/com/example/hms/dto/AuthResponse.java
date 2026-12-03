package com.example.hms.dto;

/**
 * Response payload containing the signed JWT access token issued after authentication.
 *
 * @author Deepanwitha
 */
public class AuthResponse {

    private String token;

    public AuthResponse() {
    }

    public AuthResponse(String token) {
        this.token = token;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
