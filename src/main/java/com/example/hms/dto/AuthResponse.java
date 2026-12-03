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

    public AuthResponse(String accessToken) {
        this.token = accessToken;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String accessToken) {
        this.token = accessToken;
    }
}
