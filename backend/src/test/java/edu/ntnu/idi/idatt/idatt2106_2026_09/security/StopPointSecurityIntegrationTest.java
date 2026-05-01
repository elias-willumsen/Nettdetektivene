package edu.ntnu.idi.idatt.idatt2106_2026_09.security;

import edu.ntnu.idi.idatt.idatt2106_2026_09.controller.game.StopPointController;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.stopPoint.StopPointResponseStripped;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.GlobalExceptionHandler;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.JwtService;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.game.StopPointService;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StopPointController.class)
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        AuthenticatedUserResolver.class,
        GlobalExceptionHandler.class
})
class StopPointSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StopPointService stopPointService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    void availableStops_shouldRejectUnauthenticatedRequest() throws Exception {
        mockMvc.perform(post("/stop/available")
                        .contentType("application/json")
                        .content("""
                                {
                                  "username": "posted-user"
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void availableStops_shouldAllowValidJwtAndUseAuthenticatedUser() throws Exception {
        User user = user("actual-user", "PUPIL");
        mockValidToken("valid-user-token", user);
        when(stopPointService.getPathStops(user)).thenReturn(
                List.of(new StopPointResponseStripped("Stop 1", "/assets/stop-1.png", false))
        );

        mockMvc.perform(post("/stop/available")
                        .header("Authorization", "Bearer valid-user-token")
                        .contentType("application/json")
                        .content("""
                                {
                                  "username": "posted-user"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Stop 1"))
                .andExpect(jsonPath("$[0].assetUrl").value("/assets/stop-1.png"))
                .andExpect(jsonPath("$[0].locked").value(false));

        verify(stopPointService).getPathStops(argThat(resolvedUser ->
                resolvedUser != null && "actual-user".equals(resolvedUser.getUsername())
        ));
    }

    @Test
    void availableStops_shouldRejectInvalidToken() throws Exception {
        when(jwtService.extractValidatedClaims("invalid-token"))
                .thenThrow(new IllegalArgumentException("JWT token is invalid"));

        mockMvc.perform(post("/stop/available")
                        .header("Authorization", "Bearer invalid-token")
                        .contentType("application/json")
                        .content("""
                                {
                                  "username": "posted-user"
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    private void mockValidToken(String token, User user) {
        Claims claims = org.mockito.Mockito.mock(Claims.class);
        when(claims.getSubject()).thenReturn(user.getUsername());
        when(jwtService.extractValidatedClaims(token)).thenReturn(claims);
        when(userRepository.findByUsername(user.getUsername())).thenReturn(Optional.of(user));
    }

    private User user(String username, String roleName) {
        User user = new User();
        ReflectionTestUtils.setField(user, "username", username);
        user.setRole(SystemRole.valueOf(roleName));
        user.setActive(true);
        return user;
    }
}
