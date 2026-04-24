package edu.ntnu.idi.idatt.idatt2106_2026_09.security;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.JwtService;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link JwtAuthenticationFilter}.
 * Verifies JWT parsing behavior, authentication population,
 * invalid-token handling, and existing-authentication short-circuit logic.
 */
@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private UserRepository userRepository;

    /**
     * Clears the security context after each test to avoid state leakage.
     */
    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    /**
     * Ensures requests without a Bearer token pass through untouched.
     *
     * @throws Exception if the filter invocation fails
     */
    @Test
    void doFilterInternalShouldIgnoreRequestsWithoutBearerHeader() throws Exception {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, userRepository);
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();

        filter.doFilter(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(jwtService, never()).extractValidatedClaims(org.mockito.ArgumentMatchers.anyString());
    }

    /**
     * Ensures the filter does not overwrite an already-authenticated security context.
     *
     * @throws Exception if the filter invocation fails
     */
    @Test
    void doFilterInternalShouldNotOverwriteExistingAuthentication() throws Exception {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, userRepository);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("existing-user", null)
        );

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer valid-token");

        filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        assertThat(SecurityContextHolder.getContext().getAuthentication().getPrincipal())
                .isEqualTo("existing-user");
        verify(jwtService, never()).extractValidatedClaims("valid-token");
    }

    /**
     * Ensures a valid JWT for an active user populates the security context with role-prefixed authorities.
     *
     * @throws Exception if the filter invocation fails
     */
    @Test
    void doFilterInternalShouldAuthenticateActiveUserForValidToken() throws Exception {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, userRepository);
        User user = user("TEACHER");
        Claims claims = org.mockito.Mockito.mock(Claims.class);

        when(claims.getSubject()).thenReturn(user.getUsername());
        when(jwtService.extractValidatedClaims("valid-token")).thenReturn(claims);
        when(userRepository.findByUsername(
                user.getUsername()
        )).thenReturn(Optional.of(user));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer valid-token");

        filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication().getPrincipal()).isEqualTo(user);
        assertThat(SecurityContextHolder.getContext().getAuthentication().getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_TEACHER");
    }

    /**
     * Ensures invalid or expired tokens are rejected by leaving the context unauthenticated.
     *
     * @throws Exception if the filter invocation fails
     */
    @Test
    void doFilterInternalShouldRejectInvalidToken() throws Exception {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, userRepository);
        when(jwtService.extractValidatedClaims("expired-token"))
                .thenThrow(new IllegalArgumentException("JWT token is expired"));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer expired-token");

        filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(userRepository, never()).findByUsername(
                org.mockito.ArgumentMatchers.any()
        );
    }

    /**
     * Ensures inactive users resolved from an otherwise valid token are not authenticated.
     *
     * @throws Exception if the filter invocation fails
     */
    @Test
    void doFilterInternalShouldRejectInactiveUser() throws Exception {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, userRepository);
        User user = user("TEACHER");
        user.setActive(false);
        Claims claims = org.mockito.Mockito.mock(Claims.class);

        when(claims.getSubject()).thenReturn(user.getUsername());
        when(jwtService.extractValidatedClaims("valid-token")).thenReturn(claims);
        when(userRepository.findByUsername(
                user.getUsername()
        )).thenReturn(Optional.of(user));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer valid-token");

        filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    /**
     * Creates an active persisted user fixture.
     *
     * @param roleName role name granted to the user
     * @return user fixture
     */
    private User user(String roleName) {
        SystemRole role = SystemRole.valueOf(roleName);

        User user = new User();
        ReflectionTestUtils.setField(user, "username", "testOscar");
        user.setRole(role);
        user.setActive(true);
        return user;
    }
}
