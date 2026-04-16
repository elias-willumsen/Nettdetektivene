package edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.InvalidPasswordResetTokenException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.auth.PasswordResetToken;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.auth.PasswordResetTokenRepository;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service responsible for issuing and consuming one-time password reset tokens.
 */
@Service
@RequiredArgsConstructor
public class PasswordResetTokenService {

    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final JwtService jwtService;

    /**
     * Issues a new one-time password reset token and invalidates any existing active tokens.
     *
     * @param user token owner
     * @return issued JWT token details
     */
    @Transactional
    public JwtService.JwtToken issuePasswordResetToken(User user) {
        validateUser(user);
        revokeActiveTokens(user);

        UUID tokenId = UUID.randomUUID();
        JwtService.JwtToken jwtToken = jwtService.issuePasswordResetToken(user, tokenId);

        PasswordResetToken token = new PasswordResetToken();
        token.setId(tokenId);
        token.setUser(user);
        token.setExpiresAt(jwtToken.expiresAt());
        token.setUsed(false);
        passwordResetTokenRepository.save(token);

        return jwtToken;
    }

    /**
     * Consumes a one-time password reset token for the given user.
     *
     * @param tokenId token identifier from the validated JWT
     * @param user token owner
     */
    @Transactional
    public void consumePasswordResetToken(
            UUID tokenId,
            User user
    ) {
        validateUser(user);
        if (tokenId == null) {
            throw new InvalidPasswordResetTokenException("Invalid password reset token");
        }

        PasswordResetToken token = passwordResetTokenRepository.findByIdAndUserAndUsedFalseAndExpiresAtAfter(
                        tokenId,
                        user,
                        LocalDateTime.now()
                )
                .orElseThrow(() -> new InvalidPasswordResetTokenException("Invalid password reset token"));

        token.setUsed(true);
        token.setUsedAt(LocalDateTime.now());
        passwordResetTokenRepository.save(token);
    }

    /**
     * Marks any active password reset tokens for the user as used so they cannot be replayed.
     *
     * @param user token owner
     */
    @Transactional
    public void revokeActiveTokens(User user) {
        validateUser(user);

        LocalDateTime now = LocalDateTime.now();
        List<PasswordResetToken> tokens = passwordResetTokenRepository.findAllByUserAndUsedFalseAndExpiresAtAfter(user, now);
        for (PasswordResetToken token : tokens) {
            token.setUsed(true);
            token.setUsedAt(now);
        }
        passwordResetTokenRepository.saveAll(tokens);
    }

    /**
     * Deletes all password reset tokens belonging to a user.
     * Used during account deletion to prevent token rows from referencing a deleted user.
     *
     * @param user token owner
     */
    @Transactional
    public void deleteAllTokens(User user) {
        validateUser(user);
        passwordResetTokenRepository.deleteAllByUser(user);
    }

    /**
     * Validates a password reset JWT and returns its claims.
     *
     * @param token signed password reset token
     * @return validated claims
     */
    public Claims extractValidatedPasswordResetClaims(String token) {
        return jwtService.extractValidatedPasswordResetClaims(token);
    }

    private void validateUser(User user) {
        if (user == null || user.getEmployeeId() == null) {
            throw new IllegalArgumentException("user must be a persisted user");
        }
    }
}
