package com.example.hms.service;

import com.example.hms.config.JwtService;
import com.example.hms.dto.AuthRequest;
import com.example.hms.dto.AuthResponse;
import com.example.hms.entity.Role;
import com.example.hms.entity.User;
import com.example.hms.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Application service handling account registration, credential verification,
 * and JWT issuance for authenticated users.
 *
 * @author Deepanwitha
 */
@Service
public class AuthService {

    private static final String INVALID_CREDENTIALS_MESSAGE = "Invalid email or password";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /**
     * Registers a new user account after validating email uniqueness and hashing the password.
     *
     * @param registrationRequest validated registration details
     * @return confirmation message upon successful persistence
     * @throws IllegalArgumentException if the email address is already registered
     */
    public String registerAccount(AuthRequest registrationRequest) {
        if (userRepository.existsByEmail(registrationRequest.getEmail())) {
            throw new IllegalArgumentException("Email is already registered");
        }

        User newUser = buildNewUser(registrationRequest);
        userRepository.save(newUser);

        return "User registered successfully";
    }

    /**
     * Verifies user credentials against the stored BCrypt hash and issues a signed JWT.
     * Uses an identical error message for unknown emails and wrong passwords to prevent account enumeration.
     *
     * @param loginRequest validated login credentials
     * @return {@link AuthResponse} containing the signed JWT
     * @throws IllegalArgumentException if authentication fails
     */
    public AuthResponse authenticateUser(AuthRequest loginRequest) {
        User registeredUser = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new IllegalArgumentException(INVALID_CREDENTIALS_MESSAGE));

        if (!passwordEncoder.matches(loginRequest.getPassword(), registeredUser.getPassword())) {
            throw new IllegalArgumentException(INVALID_CREDENTIALS_MESSAGE);
        }

        String accessToken = jwtService.issueAccessToken(registeredUser.getEmail());
        return new AuthResponse(accessToken);
    }

    /** Public self-registration always assigns Role.USER to prevent privilege escalation. */
    private User buildNewUser(AuthRequest registrationRequest) {
        return User.builder()
                .name(registrationRequest.getName())
                .email(registrationRequest.getEmail())
                .password(passwordEncoder.encode(registrationRequest.getPassword()))
                .role(Role.USER)
                .build();
    }
}
