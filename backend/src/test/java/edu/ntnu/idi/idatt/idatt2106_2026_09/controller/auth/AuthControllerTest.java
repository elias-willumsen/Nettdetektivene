package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.ntnu.idi.idatt.idatt2106_2026_09.controller.ControllerTestSecurityConfig;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.LoginRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.LoginResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.RefreshTokenRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.GlobalExceptionHandler;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.InvalidRefreshTokenException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.JwtAuthenticationFilter;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.SecurityConfig;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.AuthService;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.JwtService;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.RegistrationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

    @MockitoBean
    private RegistrationService registrationService;

    @MockitoBean
    private JwtService jwtService;

    /**
     * Ensures the public login endpoint returns the expected JSON payload on success.
     *
     * @throws Exception if the request fails
     */
    @Test
    void loginShouldReturnOkWithLoginResponseJson() throws Exception {
        LoginRequest request = new LoginRequest("okmartin",  "password123");
        LoginResponse response = new LoginResponse(
                "access-token",
                "refresh-token",
                LocalDateTime.of(2026, 3, 28, 12, 0),
                LocalDateTime.of(2026, 3, 29, 12, 0),
                "okmartin",
                SystemRole.TEACHER
        );
        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"))
                .andExpect(jsonPath("$.username").value("okmartin"))
                .andExpect(jsonPath("$.role").value("TEACHER"));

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
                  "username": "not-a-username",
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
