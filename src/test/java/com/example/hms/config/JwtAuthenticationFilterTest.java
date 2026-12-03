package com.example.hms.config;

import com.example.hms.entity.Role;
import com.example.hms.entity.User;
import com.example.hms.repository.UserRepository;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link JwtAuthenticationFilter} verifying header parsing,
 * security context population, and graceful handling of invalid or missing tokens.
 *
 * @author Deepanwitha
 */
@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FilterChain filterChain;

    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @BeforeEach
    void setUpFilter() {
        jwtAuthenticationFilter = new JwtAuthenticationFilter(jwtService, userRepository);
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldContinueFilterChainWhenAuthorizationHeaderIsMissing() throws Exception {
        MockHttpServletRequest servletRequest = new MockHttpServletRequest();
        MockHttpServletResponse servletResponse = new MockHttpServletResponse();

        jwtAuthenticationFilter.doFilter(servletRequest, servletResponse, filterChain);

        verify(filterChain).doFilter(servletRequest, servletResponse);
        verifyNoInteractions(jwtService, userRepository);
    }

    @Test
    void shouldAuthenticateRequestWithValidBearerToken() throws Exception {
        String userEmail = "admin@example.com";
        String bearerToken = "valid-token";

        MockHttpServletRequest servletRequest = new MockHttpServletRequest();
        servletRequest.addHeader("Authorization", "Bearer " + bearerToken);
        MockHttpServletResponse servletResponse = new MockHttpServletResponse();

        User registeredUser = User.builder()
                .email(userEmail)
                .role(Role.USER)
                .build();

        when(jwtService.extractSubjectEmail(bearerToken)).thenReturn(userEmail);
        when(userRepository.findByEmail(userEmail)).thenReturn(Optional.of(registeredUser));
        when(jwtService.validateAccessToken(bearerToken, userEmail)).thenReturn(true);

        jwtAuthenticationFilter.doFilter(servletRequest, servletResponse, filterChain);

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals(userEmail, SecurityContextHolder.getContext().getAuthentication().getPrincipal());

        verify(filterChain).doFilter(servletRequest, servletResponse);
    }

    @Test
    void shouldLeaveSecurityContextEmptyForInvalidToken() throws Exception {
        MockHttpServletRequest servletRequest = new MockHttpServletRequest();
        servletRequest.addHeader("Authorization", "Bearer invalid-token");
        MockHttpServletResponse servletResponse = new MockHttpServletResponse();

        when(jwtService.extractSubjectEmail("invalid-token"))
                .thenThrow(new IllegalArgumentException("Invalid token"));

        jwtAuthenticationFilter.doFilter(servletRequest, servletResponse, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(servletRequest, servletResponse);
    }

    @Test
    void shouldNotAuthenticateWhenUserDoesNotExist() throws Exception {
        String unknownEmail = "unknown@example.com";
        String bearerToken = "valid-token";

        MockHttpServletRequest servletRequest = new MockHttpServletRequest();
        servletRequest.addHeader("Authorization", "Bearer " + bearerToken);
        MockHttpServletResponse servletResponse = new MockHttpServletResponse();

        when(jwtService.extractSubjectEmail(bearerToken)).thenReturn(unknownEmail);
        when(userRepository.findByEmail(unknownEmail)).thenReturn(Optional.empty());

        jwtAuthenticationFilter.doFilter(servletRequest, servletResponse, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(servletRequest, servletResponse);
    }
}
