package edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.InvalidRefreshTokenException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.auth.RefreshToken;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.auth.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service responsible for issuing, rotating, validating,
 * and revoking server-side hashed refresh tokens.
 * Plaintext refresh tokens are never persisted.
 */
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private static final String TOKEN_PART_SEPARATOR = ".";

    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${security.jwt.refresh-token-expiration-ms:25200000}")
    private long refreshTokenExpirationMs;

    /**
     * Issues a new refresh token for the given user.
     * Only the hashed value is stored server-side; the plaintext token is returned once.
     *
     * @param user authenticated user
     * @return issued plaintext refresh token details
     */
    @Transactional
    public IssuedRefreshToken issueRefreshToken(User user) {
        validateUser(user);

        UUID tokenId = UUID.randomUUID();
        String rawSecret = generateRefreshTokenSecret();
        String rawToken = buildRefreshTokenValue(tokenId, rawSecret);
        LocalDateTime expiresAt = LocalDateTime.now().plus(Duration.ofMillis(refreshTokenExpirationMs));

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setId(tokenId);
        refreshToken.setTokenHash(passwordEncoder.encode(rawSecret));
        refreshToken.setUser(user);
        refreshToken.setExpiresAt(expiresAt);
        refreshToken.setRevoked(false);
        refreshToken.setRevokedAt(null);
        refreshTokenRepository.save(refreshToken);

        return new IssuedRefreshToken(rawToken, expiresAt);
    }

    /**
     * Validates a plaintext refresh token value and returns the active persisted token if valid.
     *
     * @param token plaintext refresh token value
     * @return valid persisted refresh token
     * @throws IllegalArgumentException if the token is invalid, revoked, or expired
     */
    public RefreshToken validateRefreshToken(String token) {
        if (token == null || token.isBlank()) {
            throw new InvalidRefreshTokenException("Invalid refresh token");
        }

        ParsedRefreshToken parsedToken = parseStructuredToken(token);
        if (parsedToken != null) {
            RefreshToken refreshToken = refreshTokenRepository.findByIdAndRevokedFalseAndExpiresAtAfter(
                            parsedToken.tokenId(),
                            LocalDateTime.now()
                    )
                    .orElseThrow(() -> new InvalidRefreshTokenException("Invalid refresh token"));

            if (passwordEncoder.matches(parsedToken.secret(), refreshToken.getTokenHash())) {
                return refreshToken;
            }

            throw new InvalidRefreshTokenException("Invalid refresh token");
        }

        LocalDateTime now = LocalDateTime.now();
        List<RefreshToken> refreshTokens = refreshTokenRepository.findAllByRevokedFalseAndExpiresAtAfter(now);

        for (RefreshToken refreshToken : refreshTokens) {
            if (passwordEncoder.matches(token, refreshToken.getTokenHash())) {
                return refreshToken;
            }
        }

        throw new InvalidRefreshTokenException("Invalid refresh token");
    }

    /**
     * Rotates a refresh token by revoking the current token and issuing a replacement.
     *
     * @param token refresh token value to rotate
     * @return newly issued plaintext refresh token details
     */
    @Transactional
    public IssuedRefreshToken rotateRefreshToken(String token) {
        RefreshToken currentToken = validateRefreshToken(token);
        return rotateValidatedRefreshToken(currentToken);
    }

    /**
     * Rotates an already-validated refresh token by revoking it and issuing a replacement.
     *
     * @param currentToken validated persisted refresh token
     * @return newly issued plaintext refresh token details
     */
    @Transactional
    public IssuedRefreshToken rotateValidatedRefreshToken(RefreshToken currentToken) {
        currentToken.setRevoked(true);
        currentToken.setRevokedAt(LocalDateTime.now());
        refreshTokenRepository.save(currentToken);
        return issueRefreshToken(currentToken.getUser());
    }

    /**
     * Revokes a refresh token value if it exists.
     *
     * @param token refresh token value to revoke
     */
    @Transactional
    public void revokeRefreshToken(String token) {
        if (token == null || token.isBlank()) {
            return;
        }

        ParsedRefreshToken parsedToken = parseStructuredToken(token);
        if (parsedToken != null) {
            refreshTokenRepository.findByIdAndRevokedFalseAndExpiresAtAfter(
                            parsedToken.tokenId(),
                            LocalDateTime.now()
                    )
                    .filter(refreshToken -> passwordEncoder.matches(parsedToken.secret(), refreshToken.getTokenHash()))
                    .ifPresent(refreshToken -> {
                        LocalDateTime now = LocalDateTime.now();
                        refreshToken.setRevoked(true);
                        refreshToken.setRevokedAt(now);
                        refreshTokenRepository.save(refreshToken);
                    });
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        List<RefreshToken> refreshTokens = refreshTokenRepository.findAllByRevokedFalseAndExpiresAtAfter(now);
        for (RefreshToken refreshToken : refreshTokens) {
            if (passwordEncoder.matches(token, refreshToken.getTokenHash())) {
                refreshToken.setRevoked(true);
                refreshToken.setRevokedAt(now);
                refreshTokenRepository.save(refreshToken);
                return;
            }
        }
    }

    /**
     * Revokes all active refresh tokens belonging to a given user.
     *
     * @param user owner of the refresh tokens
     */
    @Transactional
    public void revokeAllRefreshTokens(User user) {
        validateUser(user);

        LocalDateTime now = LocalDateTime.now();
        List<RefreshToken> refreshTokens = refreshTokenRepository.findAllByUserAndRevokedFalseAndExpiresAtAfter(
                user,
                now
        );

        for (RefreshToken refreshToken : refreshTokens) {
            refreshToken.setRevoked(true);
            refreshToken.setRevokedAt(now);
        }

        refreshTokenRepository.saveAll(refreshTokens);
    }

    /**
     * Deletes all refresh tokens belonging to a user.
     * Used during account deletion to avoid leaving token rows that still reference the user.
     *
     * @param user owner of the refresh tokens
     */
    @Transactional
    public void deleteAllRefreshTokens(User user) {
        validateUser(user);
        refreshTokenRepository.deleteAllByUser(user);
    }

    /**
     * Validates that a user reference is present and persisted.
     *
     * @param user user to validate
     */
    private void validateUser(User user) {
        if (user == null || user.getUsername() == null || user.getUsername().isBlank()) {
            throw new IllegalArgumentException("user must be a persisted user");
        }
    }

    /**
     * Generates an opaque refresh token value.
     *
     * @return opaque refresh token string
     */
    private String generateRefreshTokenSecret() {
        return UUID.randomUUID().toString().replace("-", "")
                + UUID.randomUUID().toString().replace("-", "");
    }

    private String buildRefreshTokenValue(
            UUID tokenId,
            String secret
    ) {
        return tokenId + TOKEN_PART_SEPARATOR + secret;
    }

    private ParsedRefreshToken parseStructuredToken(String token) {
        int separatorIndex = token.indexOf(TOKEN_PART_SEPARATOR);
        if (separatorIndex <= 0 || separatorIndex == token.length() - 1) {
            return null;
        }

        try {
            UUID tokenId = UUID.fromString(token.substring(0, separatorIndex));
            String secret = token.substring(separatorIndex + 1);
            if (secret.isBlank()) {
                return null;
            }
            return new ParsedRefreshToken(tokenId, secret);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    /**
     * Value object describing a newly issued plaintext refresh token.
     *
     * @param token plaintext refresh token shown once to the client
     * @param expiresAt refresh token expiration timestamp
     */
    public record IssuedRefreshToken(String token, LocalDateTime expiresAt) {
    }

    private record ParsedRefreshToken(UUID tokenId, String secret) {
    }
}
