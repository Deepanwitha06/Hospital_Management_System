package com.example.hms.config;

import com.example.hms.entity.User;
import com.example.hms.repository.UserRepository;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Servlet filter executed once per request to authenticate Bearer JWT tokens
 * and populate Spring Security's {@link SecurityContextHolder}.
 *
 * @author Deepanwitha
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse,
            FilterChain filterChain) throws ServletException, IOException {

        String bearerToken = extractBearerToken(httpRequest);
        if (bearerToken != null) {
            authenticateFromToken(bearerToken);
        }

        filterChain.doFilter(httpRequest, httpResponse);
    }

    private String extractBearerToken(HttpServletRequest httpRequest) {
        String authorizationHeader = httpRequest.getHeader(AUTHORIZATION_HEADER);
        if (authorizationHeader == null || !authorizationHeader.startsWith(BEARER_PREFIX)) {
            return null;
        }
        return authorizationHeader.substring(BEARER_PREFIX.length());
    }

    private void authenticateFromToken(String jwtToken) {
        try {
            String userEmail = jwtService.extractSubjectEmail(jwtToken);
            if (userEmail == null || SecurityContextHolder.getContext().getAuthentication() != null) {
                return;
            }

            Optional<User> matchedUser = userRepository.findByEmail(userEmail);
            if (matchedUser.isEmpty()) {
                return;
            }

            User authenticatedUser = matchedUser.get();
            if (!jwtService.validateAccessToken(jwtToken, authenticatedUser.getEmail())) {
                return;
            }

            // Prefix enum name with ROLE_ to align with Spring Security's default authority convention
            SimpleGrantedAuthority grantedAuthority =
                    new SimpleGrantedAuthority("ROLE_" + authenticatedUser.getRole().name());

            UsernamePasswordAuthenticationToken authenticationToken =
                    new UsernamePasswordAuthenticationToken(
                            authenticatedUser.getEmail(),
                            null,
                            List.of(grantedAuthority));

            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        } catch (JwtException | IllegalArgumentException exception) {
            // Ensure no stale or partial security context survives a rejected token
            SecurityContextHolder.clearContext();
        }
    }
}
