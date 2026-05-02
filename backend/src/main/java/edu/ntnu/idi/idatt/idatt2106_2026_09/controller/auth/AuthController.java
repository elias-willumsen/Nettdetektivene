package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.LoginRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.LoginResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.RegisterRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.RegisterResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.InvalidRefreshTokenException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.AuthService;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.AuthSessionResult;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.RegistrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * REST controller exposing authentication endpoints for login, register
 * token refresh, and logout operations.
 */
@Tag(name = "Authentication", description = "Endpoints for login, token refresh, and logout")
@RestController
@RequestMapping({"/auth"})
@RequiredArgsConstructor
public class AuthController {

    /** Cookie name used to transport the httpOnly refresh token. */
    static final String REFRESH_COOKIE_NAME = "refresh_token";

    private final AuthService authService;
    private final RegistrationService registrationService;

    /**
     * When {@code true}, the refresh token cookie is flagged {@code Secure} and only sent over HTTPS.
     * Set to {@code false} for local HTTP development; must be {@code true} in production.
     */
    @Value("${security.jwt.refresh-token-cookie-secure:false}")
    private boolean refreshCookieSecure;

    @Operation(
            summary = "Register user",
            description = "Registers a new user and connects the user to a school."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registration successful"),
            @ApiResponse(responseCode = "400", description = "Invalid registration request payload", content = @Content),
            @ApiResponse(responseCode = "409", description = "Username already exists", content = @Content)
    })
    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        RegisterResponse response = registrationService.register(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Authenticates a user, sets the refresh token as an httpOnly cookie,
     * and returns the access token and session metadata in the response body.
     *
     * @param request login request payload
     * @param response HTTP response used to attach the refresh token cookie
     * @return authentication response with the access token and metadata
     * @throws NoSuchAlgorithmException if token generation fails
     */
    @Operation(
            summary = "Authenticate user",
            description = "Authenticates a user. The refresh token is delivered as an httpOnly cookie."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Authentication successful"),
            @ApiResponse(responseCode = "400", description = "Invalid login request payload", content = @Content),
            @ApiResponse(responseCode = "401", description = "Invalid credentials", content = @Content)
    })
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse response
    ) throws NoSuchAlgorithmException {
        AuthSessionResult result = authService.login(request);
        setRefreshCookie(response, result.rawRefreshToken(), result.loginResponse().refreshTokenExpiresAt());
        return ResponseEntity.ok(result.loginResponse());
    }

    /**
     * Reads the refresh token from the httpOnly cookie, rotates it,
     * sets a new cookie, and returns a fresh access token.
     *
     * @param refreshTokenCookie refresh token read from the {@code refresh_token} cookie
     * @param response HTTP response used to set the rotated refresh token cookie
     * @return authentication response with the new access token and metadata
     */
    @Operation(
            summary = "Refresh authentication tokens",
            description = "Rotates the refresh token cookie and returns a new access token."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tokens refreshed successfully"),
            @ApiResponse(responseCode = "401", description = "Refresh token cookie missing or invalid", content = @Content)
    })
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(
            @CookieValue(name = REFRESH_COOKIE_NAME, required = false) String refreshTokenCookie,
            HttpServletResponse response
    ) {
        if (refreshTokenCookie == null || refreshTokenCookie.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        try {
            AuthSessionResult result = authService.refresh(refreshTokenCookie);
            setRefreshCookie(response, result.rawRefreshToken(), result.loginResponse().refreshTokenExpiresAt());
            return ResponseEntity.ok(result.loginResponse());
        } catch (InvalidRefreshTokenException ex) {
            clearRefreshCookie(response);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    /**
     * Reads the refresh token cookie, revokes it server-side, and clears the cookie.
     * This operation is best-effort: missing or already-revoked cookies still yield 204.
     *
     * @param refreshTokenCookie refresh token read from the {@code refresh_token} cookie
     * @param response HTTP response used to clear the refresh token cookie
     * @return empty 204 response
     */
    @Operation(
            summary = "Logout session",
            description = "Revokes the refresh token cookie and clears it. Best-effort — always returns 204."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Session terminated successfully")
    })
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = REFRESH_COOKIE_NAME, required = false) String refreshTokenCookie,
            HttpServletResponse response
    ) {
        if (refreshTokenCookie != null && !refreshTokenCookie.isBlank()) {
            authService.logout(refreshTokenCookie);
        }
        clearRefreshCookie(response);
        return ResponseEntity.noContent().build();
    }

    /**
     * Adds a {@code Set-Cookie} header that stores the refresh token as an httpOnly cookie.
     *
     * @param response HTTP response to write the header to
     * @param token raw refresh token value
     * @param expiresAt absolute expiry time used to compute {@code Max-Age}
     */
    private void setRefreshCookie(HttpServletResponse response, String token, LocalDateTime expiresAt) {
        long maxAgeSeconds = Math.max(0, Duration.between(LocalDateTime.now(), expiresAt).getSeconds());
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE_NAME, token)
                .httpOnly(true)
                .secure(refreshCookieSecure)
                .path("/")
                .sameSite("Strict")
                .maxAge(maxAgeSeconds)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    /**
     * Adds a {@code Set-Cookie} header that immediately expires the refresh token cookie.
     *
     * @param response HTTP response to write the header to
     */
    private void clearRefreshCookie(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE_NAME, "")
                .httpOnly(true)
                .secure(refreshCookieSecure)
                .path("/")
                .sameSite("Strict")
                .maxAge(0)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
