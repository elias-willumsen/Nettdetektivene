package edu.ntnu.idi.idatt.idatt2106_2026_09.security;

import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.GlobalExceptionHandler;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.JwtService;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * MVC integration tests for the security configuration and filter chain.
 * Verifies authenticated access, invalid-token rejection, and method-security role enforcement.
 */
@WebMvcTest(controllers = SecurityConfigIntegrationTest.SecurityProbeController.class)
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        GlobalExceptionHandler.class,
        SecurityConfigIntegrationTest.SecurityProbeController.class
})
class SecurityConfigIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    /**
     * Ensures requests to protected endpoints are blocked when no authentication is present.
     *
     * @throws Exception if the request fails
     */
    @Test
    void protectedEndpointShouldRejectUnauthenticatedRequest() throws Exception {
        mockMvc.perform(get("/security-test/authenticated"))
                .andExpect(status().isForbidden());
    }

    /**
     * Ensures a valid JWT for an active user grants access to authenticated endpoints.
     *
     * @throws Exception if the request fails
     */
    @Test
    void protectedEndpointShouldAllowValidAuthenticatedUser() throws Exception {
        User user = user("PUPIL");
        mockValidToken("valid-user-token", user);

        mockMvc.perform(get("/security-test/authenticated")
                        .header("Authorization", "Bearer valid-user-token"))
                .andExpect(status().isOk())
                .andExpect(content().string("authenticated"));
    }

    /**
     * Ensures invalid tokens do not authenticate the caller.
     *
     * @throws Exception if the request fails
     */
    @Test
    void protectedEndpointShouldRejectInvalidToken() throws Exception {
        when(jwtService.extractValidatedClaims("invalid-token"))
                .thenThrow(new IllegalArgumentException("JWT token is invalid"));

        mockMvc.perform(get("/security-test/authenticated")
                        .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isForbidden());
    }

    /**
     * Ensures expired tokens do not authenticate the caller.
     *
     * @throws Exception if the request fails
     */
    @Test
    void protectedEndpointShouldRejectExpiredToken() throws Exception {
        when(jwtService.extractValidatedClaims("expired-token"))
                .thenThrow(new IllegalArgumentException("JWT token is expired"));

        mockMvc.perform(get("/security-test/authenticated")
                        .header("Authorization", "Bearer expired-token"))
                .andExpect(status().isForbidden());
    }

    /**
     * Ensures method-level teacher restrictions deny authenticated users without the teacher role.
     *
     * @throws Exception if the request fails
     */
    @Test
    void adminEndpointShouldRejectNonAdminUser() throws Exception {
        User user = user("PUPIL");
        mockValidToken("valid-pupil-token", user);

        mockMvc.perform(get("/security-test/teacher")
                        .header("Authorization", "Bearer valid-pupil-token"))
                .andExpect(status().isForbidden());
    }

    /**
     * Ensures method-level teacher restrictions allow authenticated teacher users.
     *
     * @throws Exception if the request fails
     */
    @Test
    void adminEndpointShouldAllowAdminUser() throws Exception {
        User user = user("TEACHER");
        mockValidToken("valid-teacher-token", user);

        mockMvc.perform(get("/security-test/teacher")
                        .header("Authorization", "Bearer valid-teacher-token"))
                .andExpect(status().isOk())
                .andExpect(content().string("teacher"));
    }

    /**
     * Configures a token to resolve to the given persisted user.
     *
     * @param token raw bearer token
     * @param user resolved domain user
     */
    private void mockValidToken(String token, User user) {
        Claims claims = org.mockito.Mockito.mock(Claims.class);
        when(claims.getSubject()).thenReturn(user.getUsername());
        when(jwtService.extractValidatedClaims(token)).thenReturn(claims);
        when(userRepository.findByUsername(
                user.getUsername()
        )).thenReturn(Optional.of(user));
    }

    /**
     * Creates a persisted active user fixture for the given role.
     *
     * @param roleName role to assign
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

    /**
     * Test-only controller used to probe authenticated and role-restricted access.
     */
    @RestController
    @RequestMapping("/security-test")
    static class SecurityProbeController {

        /**
         * Returns a simple authenticated-only response.
         *
         * @return marker response for authenticated callers
         */
        @GetMapping("/authenticated")
        public String authenticated() {
            return "authenticated";
        }

        /**
         * Returns a response that requires the ADMIN role.
         *
         * @return marker response for teachers
         */
        @PreAuthorize("hasRole('TEACHER')")
        @GetMapping("/teacher")
        public String teacher() {
            return "teacher";
        }
    }
}
