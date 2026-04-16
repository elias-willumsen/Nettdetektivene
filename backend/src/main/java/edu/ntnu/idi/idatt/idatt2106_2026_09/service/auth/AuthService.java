package edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.LoginRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.LoginResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.RefreshTokenRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.AuthenticationRequestException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.InvalidCredentialsException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.InvalidRefreshTokenException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.auth.RefreshToken;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.Organization;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.management.OrganizationRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.management.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Service responsible for organization-scoped authentication workflows.
 * Handles login, JWT issuance, refresh token rotation, and logout revocation.
 * Refresh tokens are hashed server-side and plaintext values are never persisted.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final LoginRateLimitService loginRateLimitService;
    private final AuthAuditService authAuditService;

    /**
     * Authenticates an active user within an organization and issues new access and refresh tokens.
     *
     * @param request login request containing organization name, email, and password
     * @return login response containing the issued tokens and user context
     * @throws IllegalArgumentException if credentials are invalid or required input is blank
     */
    public LoginResponse login(LoginRequest request) {
        if (request == null) {
            throw new AuthenticationRequestException("request must not be null");
        }

        validateRequiredInput("organizationName", request.organizationName());
        validateRequiredInput("email", request.email());
        validateRequiredInput("password", request.password());

        String normalizedOrganizationName = request.organizationName().trim();
        String normalizedEmail = normalizeEmail(request.email());
        loginRateLimitService.checkLoginAllowed(normalizedOrganizationName, normalizedEmail);

        Organization organization = organizationRepository.findByName(normalizedOrganizationName)
                .orElseThrow(() -> invalidCredentials(normalizedOrganizationName, normalizedEmail));

        User user = userRepository.findByOrganizationAndEmail(organization, normalizedEmail)
                .orElseThrow(() -> invalidCredentials(normalizedOrganizationName, normalizedEmail));

        if (!user.isActive() || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw invalidCredentials(normalizedOrganizationName, normalizedEmail);
        }

        JwtService.JwtToken accessToken = jwtService.issueAccessToken(user);
        RefreshTokenService.IssuedRefreshToken refreshToken = refreshTokenService.issueRefreshToken(user);
        loginRateLimitService.recordSuccessfulLogin(normalizedOrganizationName, normalizedEmail);
        authAuditService.logLoginSuccess(user);
        return toLoginResponse(user, accessToken, refreshToken);
    }

    /**
     * Validates and rotates a refresh token, then issues a new access token.
     *
     * @param request refresh token request payload containing the token to rotate
     * @return login response containing the rotated refresh token and new access token
     * @throws IllegalArgumentException if the refresh token is invalid
     */
    public LoginResponse refresh(RefreshTokenRequest request) {
        if (request == null) {
            throw new AuthenticationRequestException("request must not be null");
        }

        validateRequiredInput("refreshToken", request.refreshToken());
        String refreshToken = request.refreshToken();

        RefreshToken validatedToken = refreshTokenService.validateRefreshToken(refreshToken);
        User user = validatedToken.getUser();

        if (!user.isActive()) {
            throw new InvalidRefreshTokenException("Invalid refresh token");
        }

        RefreshTokenService.IssuedRefreshToken newRefreshToken =
                refreshTokenService.rotateValidatedRefreshToken(validatedToken);
        JwtService.JwtToken accessToken = jwtService.issueAccessToken(user);
        authAuditService.logTokenRefresh(user);
        return toLoginResponse(user, accessToken, newRefreshToken);
    }

    /**
     * Revokes a refresh token so it can no longer be used.
     *
     * @param request refresh token request payload containing the token to revoke
     */
    public void logout(RefreshTokenRequest request) {
        if (request == null) {
            throw new AuthenticationRequestException("request must not be null");
        }

        validateRequiredInput("refreshToken", request.refreshToken());
        String refreshToken = request.refreshToken();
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
     * Normalizes an email address for authentication lookups.
     *
     * @param email email address to normalize
     * @return normalized email
     */
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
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
        if (user == null || user.getEmployeeId() == null) {
            throw new AuthenticationRequestException("user must be a persisted user");
        }
    }

    /**
     * Creates and records a generic invalid credentials failure.
     *
     * @param organizationName normalized organization name
     * @param email normalized email address
     * @return invalid credentials exception
     */
    private InvalidCredentialsException invalidCredentials(String organizationName, String email) {
        loginRateLimitService.recordFailedLogin(organizationName, email);
        authAuditService.logLoginFailure(organizationName, email);
        return new InvalidCredentialsException("Invalid credentials");
    }

    /**
     * Builds a login response from the authenticated user and issued tokens.
     *
     * @param user authenticated user
     * @param accessToken issued access token details
     * @param refreshToken issued refresh token
     * @return response payload for the client
     */
    private LoginResponse toLoginResponse(
            User user,
            JwtService.JwtToken accessToken,
            RefreshTokenService.IssuedRefreshToken refreshToken
    ) {
        return new LoginResponse(
                accessToken.token(),
                refreshToken.token(),
                accessToken.expiresAt(),
                refreshToken.expiresAt(),
                user.getEmployeeId(),
                user.getOrganization().getId(),
                user.getEmail(),
                user.getRole()
        );
    }
}
