package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.ntnu.idi.idatt.idatt2106_2026_09.controller.ControllerTestSecurityConfig;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.LoginRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.LoginResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.GlobalExceptionHandler;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.InvalidRefreshTokenException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.JwtAuthenticationFilter;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.SecurityConfig;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.AuthService;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.AuthSessionResult;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.JwtService;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.RegistrationService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * MVC tests for {@link AuthController}.
 * Verifies authentication endpoint HTTP behavior, cookie delivery,
 * JSON responses, security access rules, and service delegation.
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
     * Ensures the login endpoint returns an access token in the body and
     * sets the refresh token as an httpOnly cookie.
     *
     * @throws Exception if the request fails
     */
    @Test
    void loginShouldReturnOkWithAccessTokenAndSetRefreshCookie() throws Exception {
        LoginRequest request = new LoginRequest("okmartin", "password123");
        LoginResponse body = new LoginResponse(
                "access-token",
                LocalDateTime.of(2026, 3, 28, 12, 0),
                LocalDateTime.of(2026, 3, 29, 12, 0),
                "okmartin",
                SystemRole.TEACHER
        );
        AuthSessionResult result = new AuthSessionResult(body, "raw-refresh-token");
        when(authService.login(any(LoginRequest.class))).thenReturn(result);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").doesNotExist())
                .andExpect(jsonPath("$.username").value("okmartin"))
                .andExpect(jsonPath("$.role").value("TEACHER"))
                .andExpect(cookie().httpOnly(AuthController.REFRESH_COOKIE_NAME, true))
                .andExpect(cookie().value(AuthController.REFRESH_COOKIE_NAME, "raw-refresh-token"));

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
     * Ensures a missing refresh cookie on the refresh endpoint returns 401.
     *
     * @throws Exception if the request fails
     */
    @Test
    void refreshShouldReturnUnauthorizedWhenCookieIsMissing() throws Exception {
        mockMvc.perform(post("/auth/refresh"))
                .andExpect(status().isUnauthorized());

        verify(authService, never()).refresh(any());
    }

    /**
     * Ensures an invalid refresh cookie returns 401 and clears the cookie.
     *
     * @throws Exception if the request fails
     */
    @Test
    void refreshShouldReturnUnauthorizedAndClearCookieWhenTokenIsInvalid() throws Exception {
        when(authService.refresh(eq("invalid-token")))
                .thenThrow(new InvalidRefreshTokenException("Invalid refresh token"));

        mockMvc.perform(post("/auth/refresh")
                        .cookie(new Cookie(AuthController.REFRESH_COOKIE_NAME, "invalid-token")))
                .andExpect(status().isUnauthorized())
                .andExpect(cookie().maxAge(AuthController.REFRESH_COOKIE_NAME, 0));
    }

    /**
     * Ensures logout succeeds as a best-effort 204 with or without a refresh cookie.
     *
     * @throws Exception if the request fails
     */
    @Test
    void logoutShouldReturnNoContentAndClearCookieRegardlessOfCookiePresence() throws Exception {
        mockMvc.perform(post("/auth/logout"))
                .andExpect(status().isNoContent())
                .andExpect(cookie().maxAge(AuthController.REFRESH_COOKIE_NAME, 0));

        verify(authService, never()).logout(any());
    }

    /**
     * Ensures logout with a valid cookie delegates to the service and clears the cookie.
     *
     * @throws Exception if the request fails
     */
    @Test
    void logoutShouldDelegateToServiceAndClearCookieWhenCookiePresent() throws Exception {
        mockMvc.perform(post("/auth/logout")
                        .cookie(new Cookie(AuthController.REFRESH_COOKIE_NAME, "refresh-token-value")))
                .andExpect(status().isNoContent())
                .andExpect(cookie().maxAge(AuthController.REFRESH_COOKIE_NAME, 0));

        verify(authService).logout(eq("refresh-token-value"));
    }
}
