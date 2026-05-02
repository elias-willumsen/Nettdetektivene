package edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.LoginRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.LoginResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.AuthenticationRequestException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.InvalidCredentialsException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.InvalidRefreshTokenException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.auth.RefreshToken;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.NoSuchAlgorithmException;

/**
 * Service responsible for school-scoped authentication workflows.
 * Handles login, JWT issuance, refresh token rotation, and logout revocation.
 * Refresh tokens are hashed server-side and plaintext values are never persisted.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final LoginRateLimitService loginRateLimitService;
    private final AuthAuditService authAuditService;

    /**
     * Authenticates an active user within a school and issues new access and refresh tokens.
     *
     * @param request login request containing username and password
     * @return session result with the client-facing response body and the raw refresh token for cookie delivery
     * @throws NoSuchAlgorithmException if algorithm fails
     */
    public AuthSessionResult login(LoginRequest request) throws NoSuchAlgorithmException {
        if (request == null) {
            throw new AuthenticationRequestException("request must not be null");
        }

        validateRequiredInput("username", request.username());
        validateRequiredInput("password", request.password());

        String normalizedUsername = request.username();
        loginRateLimitService.checkLoginAllowed(normalizedUsername);


        User user = userRepository.findByUsername(normalizedUsername)
                .orElseThrow(() -> {
                    try {
                        return invalidCredentials(normalizedUsername);
                    } catch (NoSuchAlgorithmException e) {
                        throw new RuntimeException(e);
                    }
                });

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw invalidCredentials(normalizedUsername);
        }

        JwtService.JwtToken accessToken = jwtService.issueAccessToken(user);
        RefreshTokenService.IssuedRefreshToken refreshToken = refreshTokenService.issueRefreshToken(user);
        loginRateLimitService.recordSuccessfulLogin(normalizedUsername);
        authAuditService.logLoginSuccess(user);
        return toAuthSessionResult(user, accessToken, refreshToken);
    }

    /**
     * Validates and rotates a refresh token, then issues a new access token.
     *
     * @param refreshToken raw refresh token value read from the httpOnly cookie
     * @return session result with the client-facing response body and the new raw refresh token for cookie delivery
     * @throws IllegalArgumentException if the refresh token is invalid
     */
    public AuthSessionResult refresh(String refreshToken) {
        validateRequiredInput("refreshToken", refreshToken);

        RefreshToken validatedToken = refreshTokenService.validateRefreshToken(refreshToken);
        User user = validatedToken.getUser();

        RefreshTokenService.IssuedRefreshToken newRefreshToken =
                refreshTokenService.rotateValidatedRefreshToken(validatedToken);
        JwtService.JwtToken accessToken = jwtService.issueAccessToken(user);
        authAuditService.logTokenRefresh(user);
        return toAuthSessionResult(user, accessToken, newRefreshToken);
    }

    /**
     * Revokes a refresh token so it can no longer be used.
     *
     * @param refreshToken raw refresh token value read from the httpOnly cookie
     */
    public void logout(String refreshToken) {
        validateRequiredInput("refreshToken", refreshToken);
        try {
            RefreshToken validatedToken = refreshTokenService.validateRefreshToken(refreshToken);
            authAuditService.logLogout(validatedToken.getUser());
        } catch (InvalidRefreshTokenException exception) {
            // Logout audit remains best-effort when the presented token is already invalid.
        }
        refreshTokenService.revokeRefreshToken(refreshToken);
    }

    /**
     * Revokes all active sessions for a user.
     *
     * @param user user whose sessions should be revoked
     */
    public void revokeAllSessions(User user) {
        validateUser(user);
        refreshTokenService.revokeAllRefreshTokens(user);
    }

    /**
     * Validates that a required string argument contains non-blank text.
     *
     * @param fieldName name of the field being validated
     * @param value value to validate
     * @throws IllegalArgumentException if the value is null, empty, or blank
     */
    private void validateRequiredInput(String fieldName, String value) {
        if (value == null || value.isBlank()) {
            throw new AuthenticationRequestException(fieldName + " must not be blank");
        }
    }

    /**
     * Validates that a user reference is present and persisted.
     *
     * @param user user to validate
     */
    private void validateUser(User user) {
        if (user == null || user.getUsername() == null || user.getUsername().isBlank()) {
            throw new AuthenticationRequestException("user must be a persisted user");
        }
    }

    /**
     * Creates and records a generic invalid credentials failure.
     *
     * @param username normalized email address
     * @return invalid credentials exception
     * @throws NoSuchAlgorithmException if algorithm fails
     */
    private InvalidCredentialsException invalidCredentials(String username) throws NoSuchAlgorithmException {
        loginRateLimitService.recordFailedLogin(username);
        authAuditService.logLoginFailure(username);
        return new InvalidCredentialsException("Invalid credentials");
    }

    /**
     * Builds an {@link AuthSessionResult} containing the client-facing response body
     * and the raw refresh token to deliver as an httpOnly cookie.
     *
     * @param user authenticated user
     * @param accessToken issued access token details
     * @param refreshToken issued refresh token
     * @return session result with response body and raw cookie value
     */
    private AuthSessionResult toAuthSessionResult(
            User user,
            JwtService.JwtToken accessToken,
            RefreshTokenService.IssuedRefreshToken refreshToken
    ) {
        LoginResponse body = new LoginResponse(
                accessToken.token(),
                accessToken.expiresAt(),
                refreshToken.expiresAt(),
                user.getUsername(),
                user.getRole()
        );
        return new AuthSessionResult(body, refreshToken.token());
    }
}
