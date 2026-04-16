package edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.UUID;

/**
 * Service responsible for issuing JWT access tokens for authenticated users.
 */
@Service
public class JwtService {

    private static final String ISSUER = "internal-control-system";
    private static final String PURPOSE_CLAIM = "purpose";
    private static final String PASSWORD_RESET_PURPOSE = "password-reset";
    private static final long PASSWORD_RESET_TOKEN_MINUTES = 10;

    private final SecretKey signingKey;
    private final long accessTokenMinutes;

    /**
     * Creates a JWT service with the configured signing secret and token lifetime.
     *
     * @param jwtSecret signing secret used for HMAC token generation
     * @param accessTokenMinutes access token lifetime in minutes
     */
    public JwtService(
            @Value("${security.jwt.secret}") String jwtSecret,
            @Value("${security.jwt.access-token-expiration-ms:900000}") long accessTokenExpirationMs
    ) {
        if (jwtSecret == null || jwtSecret.isBlank()) {
            throw new IllegalArgumentException("JWT secret must be configured");
        }

        if (jwtSecret.length() < 32) {
            throw new IllegalArgumentException("JWT secret must be at least 32 characters long");
        }

        this.signingKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenMinutes = accessTokenExpirationMs / 60000;
    }

    /**
     * Issues a signed JWT access token for the given user.
     *
     * @param user authenticated user
     * @return token details including the access token and expiration timestamp
     */
    public JwtToken issueAccessToken(User user) {
        validateUser(user);

        LocalDateTime issuedAt = LocalDateTime.now();
        LocalDateTime expiresAt = issuedAt.plusMinutes(accessTokenMinutes);

        String token = Jwts.builder()
                .subject(user.getEmployeeId().toString())
                .issuer(ISSUER)
                .claim("org", user.getOrganization().getId().toString())
                .claim("email", user.getEmail())
                .claim("role", user.getRole().name())
                .issuedAt(Date.from(issuedAt.toInstant(ZoneOffset.UTC)))
                .expiration(Date.from(expiresAt.toInstant(ZoneOffset.UTC)))
                .signWith(signingKey)
                .compact();

        return new JwtToken(token, expiresAt);
    }

    /**
     * Issues a short-lived signed JWT proving successful recovery-key verification.
     *
     * @param user user whose password may now be reset
     * @return token details including the reset token and expiration timestamp
     */
    public JwtToken issuePasswordResetToken(
            User user,
            UUID tokenId
    ) {
        validateUser(user);
        if (tokenId == null) {
            throw new IllegalArgumentException("tokenId must not be null");
        }

        LocalDateTime issuedAt = LocalDateTime.now();
        LocalDateTime expiresAt = issuedAt.plusMinutes(PASSWORD_RESET_TOKEN_MINUTES);

        String token = Jwts.builder()
                .id(tokenId.toString())
                .subject(user.getEmployeeId().toString())
                .issuer(ISSUER)
                .claim("org", user.getOrganization().getId().toString())
                .claim(PURPOSE_CLAIM, PASSWORD_RESET_PURPOSE)
                .issuedAt(Date.from(issuedAt.toInstant(ZoneOffset.UTC)))
                .expiration(Date.from(expiresAt.toInstant(ZoneOffset.UTC)))
                .signWith(signingKey)
                .compact();

        return new JwtToken(token, expiresAt);
    }

    /**
     * Extracts the subject claim from a JWT.
     *
     * @param token signed JWT access token
     * @return token subject, corresponding to the employee identifier
     */
    public String extractSubject(String token) {
        return extractValidatedClaims(token).getSubject();
    }

    /**
     * Extracts the organization identifier claim from a JWT.
     *
     * @param token signed JWT access token
     * @return organization identifier claim
     */
    public String extractOrganizationId(String token) {
        return extractValidatedClaims(token).get("org", String.class);
    }

    /**
     * Extracts the role from a JWT.
     *
     * @param token signed JWT access token
     * @return role embedded in the token
     */
    public String extractRole(String token) {
        return extractValidatedClaims(token).get("role", String.class);
    }

    /**
     * Checks whether a JWT is expired.
     *
     * @param token signed JWT access token
     * @return {@code true} if the token is expired, otherwise {@code false}
     */
    public boolean isTokenExpired(String token) {
        Date expiration = extractValidatedClaims(token).getExpiration();
        return expiration.before(new Date());
    }

    /**
     * Validates a JWT signature and expiration.
     *
     * @param token signed JWT access token
     * @return {@code true} if the token is structurally valid and not expired, otherwise {@code false}
     */
    public boolean isTokenValid(String token) {
        try {
            Claims claims = extractValidatedClaims(token);
            return !claims.getExpiration().before(new Date());
        } catch (Exception exception) {
            return false;
        }
    }

    /**
     * Extracts validated JWT claims after verifying signature, issuer, and expiration.
     *
     * @param token signed JWT access token
     * @return validated JWT claims
     * @throws IllegalArgumentException if the token is expired
     */
    public Claims extractValidatedClaims(String token) {
        Claims claims = extractAllClaims(token);
        if (claims.getExpiration().before(new Date())) {
            throw new IllegalArgumentException("JWT token is expired");
        }
        return claims;
    }

    /**
     * Extracts validated claims from a password reset token.
     *
     * @param token signed password reset token
     * @return validated JWT claims for password reset use
     */
    public Claims extractValidatedPasswordResetClaims(String token) {
        Claims claims = extractValidatedClaims(token);
        String purpose = claims.get(PURPOSE_CLAIM, String.class);
        if (!PASSWORD_RESET_PURPOSE.equals(purpose)) {
            throw new IllegalArgumentException("JWT token has invalid purpose");
        }
        if (claims.getId() == null || claims.getId().isBlank()) {
            throw new IllegalArgumentException("JWT token is missing id");
        }
        return claims;
    }

    /**
     * Extracts all claims from a signed JWT after verifying its signature.
     *
     * @param token signed JWT access token
     * @return parsed JWT claims
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(ISSUER)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Validates that the user is present and has the identifiers required for token issuance.
     *
     * @param user authenticated user
     */
    private void validateUser(User user) {
        if (user == null
                || user.getEmployeeId() == null
                || user.getOrganization() == null
                || user.getOrganization().getId() == null
                || user.getRole() == null) {
            throw new IllegalArgumentException("user must have a valid id and organization");
        }
    }

    /**
     * Value object describing an issued JWT access token.
     *
     * @param token signed JWT access token
     * @param expiresAt access token expiration timestamp
     */
    public record JwtToken(String token, LocalDateTime expiresAt) {
    }
}
