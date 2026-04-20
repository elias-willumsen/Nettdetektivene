package edu.ntnu.idi.idatt.internal_control_system.controller.auth;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.ntnu.idi.idatt.internal_control_system.controller.ControllerTestSecurityConfig;
import edu.ntnu.idi.idatt.internal_control_system.dto.auth.LoginRequest;
import edu.ntnu.idi.idatt.internal_control_system.dto.auth.LoginResponse;
import edu.ntnu.idi.idatt.internal_control_system.dto.auth.RefreshTokenRequest;
import edu.ntnu.idi.idatt.internal_control_system.exception.GlobalExceptionHandler;
import edu.ntnu.idi.idatt.internal_control_system.exception.auth.InvalidRefreshTokenException;
import edu.ntnu.idi.idatt.internal_control_system.model.enums.SystemRole;
import edu.ntnu.idi.idatt.internal_control_system.security.SecurityConfig;
import edu.ntnu.idi.idatt.internal_control_system.service.auth.AuthService;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * MVC tests for {@link AuthController}.
 * Verifies authentication endpoint HTTP behavior, validation, JSON responses,
 * security access rules, and service delegation.
 */
@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, ControllerTestSecurityConfig.class, GlobalExceptionHandler.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthService authService;

    /**
     * Ensures the public login endpoint returns the expected JSON payload on success.
     *
     * @throws Exception if the request fails
     */
    @Test
    void loginShouldReturnOkWithLoginResponseJson() throws Exception {
        LoginRequest request = new LoginRequest("Acme", "user@acme.no", "password123");
        LoginResponse response = new LoginResponse(
                "access-token",
                "refresh-token",
                LocalDateTime.of(2026, 3, 28, 12, 0),
                LocalDateTime.of(2026, 3, 29, 12, 0),
                UUID.randomUUID(),
                UUID.randomUUID(),
                "user@acme.no",
                SystemRole.ADMIN
        );
        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"))
                .andExpect(jsonPath("$.email").value("user@acme.no"))
                .andExpect(jsonPath("$.role").value("ADMIN"));

        verify(authService).login(any(LoginRequest.class));
    }

    /**
     * Ensures invalid login payloads fail validation and do not reach the service layer.
     *
     * @throws Exception if the request fails
     */
    @Test
    void loginShouldReturnBadRequestForInvalidPayload() throws Exception {
        String invalidJson = """
                {
                  "organizationName": "",
                  "email": "not-an-email",
                  "password": "short"
                }
                """;

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verify(authService, never()).login(any());
    }

    /**
     * Ensures refresh-token failures are rendered as standardized unauthorized API errors.
     *
     * @throws Exception if the request fails
     */
    @Test
    void refreshShouldReturnUnauthorizedErrorJsonWhenTokenIsInvalid() throws Exception {
        when(authService.refresh(any(RefreshTokenRequest.class)))
                .thenThrow(new InvalidRefreshTokenException("Invalid refresh token"));

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RefreshTokenRequest("invalid-refresh-token"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Invalid refresh token"))
                .andExpect(jsonPath("$.path").value("/auth/refresh"));
    }

    /**
     * Ensures logout delegates to the service and remains a best-effort 204 response
     * without requiring authentication.
     *
     * @throws Exception if the request fails
     */
    @Test
    void logoutShouldReturnNoContentAsBestEffortWithoutAuthentication() throws Exception {
        mockMvc.perform(post("/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new RefreshTokenRequest("refresh-token-value-123")
                        )))
                .andExpect(status().isNoContent());

        verify(authService).logout(any(RefreshTokenRequest.class));
    }
}
