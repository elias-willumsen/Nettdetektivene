package edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.RecoveryKeyStatusResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.AuthenticationRequestException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.InvalidCredentialsException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.InvalidPasswordResetTokenException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.auth.RecoveryKey;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.Organization;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.auth.RecoveryKeyRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.management.OrganizationRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.management.UserRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.management.UserService;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Service responsible for account recovery key workflows.
 * Handles recovery key generation, hashing, verification,
 * and single-use lifecycle enforcement.
 */
@Service
@RequiredArgsConstructor
public class AccountRecoveryService {

    private final RecoveryKeyRepository recoveryKeyRepository;
    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    private final PasswordResetTokenService passwordResetTokenService;
    private final RecoveryRateLimitService recoveryRateLimitService;
    private final UserService userService;

    /**
     * Generates a fresh set of recovery keys for a user and invalidates any existing keys.
     *
     * @param user owner of the recovery keys
     * @param keyCount number of keys to generate
     * @return plaintext recovery keys to be shown once to the user
     * @throws IllegalArgumentException if input is invalid
     */
    @Transactional
    public List<String> generateRecoveryKeys(
            User user,
            int keyCount
    ) {
        validateUser(user);

        if (keyCount <= 0) {
            throw new IllegalArgumentException("keyCount must be greater than zero");
        }

        recoveryKeyRepository.deleteAllByUser(user);

        List<String> plaintextKeys = new ArrayList<>();
        List<RecoveryKey> recoveryKeys = new ArrayList<>();

        for (int i = 0; i < keyCount; i++) {
            String plaintextKey = generatePlaintextRecoveryKey();
            plaintextKeys.add(plaintextKey);

            RecoveryKey recoveryKey = new RecoveryKey();
            recoveryKey.setUser(user);
            recoveryKey.setOrganization(user.getOrganization());
            recoveryKey.setKeyHash(passwordEncoder.encode(plaintextKey));
            recoveryKey.setUsed(false);
            recoveryKeys.add(recoveryKey);
        }

        recoveryKeyRepository.saveAll(recoveryKeys);
        return plaintextKeys;
    }

    /**
     * Returns status information for the authenticated user's current recovery-key set.
     *
     * @param user owner of the recovery keys
     * @return counts for total, unused, and used keys
     */
    @Transactional(readOnly = true)
    public RecoveryKeyStatusResponse getRecoveryKeyStatus(User user) {
        validateUser(user);

        int totalKeys = recoveryKeyRepository.findAllByUser(user).size();
        int unusedKeys = (int) recoveryKeyRepository.countByUserAndUsedFalse(user);
        return new RecoveryKeyStatusResponse(totalKeys, unusedKeys, Math.max(0, totalKeys - unusedKeys));
    }

    /**
     * Verifies a plaintext recovery key for the given user and consumes it if valid.
     *
     * @param user owner of the recovery key
     * @param rawRecoveryKey plaintext recovery key input
     * @return {@code true} if the key is valid and unused, otherwise {@code false}
     */
    @Transactional
    public String verifyRecoveryKey(
            String organizationName,
            String email,
            String rawRecoveryKey
    ) {
        validateRequiredInput("organizationName", organizationName);
        validateRequiredInput("email", email);
        validateRequiredInput("recoveryKey", rawRecoveryKey);

        String normalizedOrganizationName = organizationName.trim();
        String normalizedEmail = normalizeEmail(email);
        recoveryRateLimitService.checkRecoveryAllowed(normalizedOrganizationName, normalizedEmail);

        Organization organization = organizationRepository.findByName(normalizedOrganizationName)
                .orElseThrow(() -> invalidRecoveryCredentials(normalizedOrganizationName, normalizedEmail));
        User user = userRepository.findByOrganizationAndEmail(organization, normalizedEmail)
                .filter(User::isActive)
                .orElseThrow(() -> invalidRecoveryCredentials(normalizedOrganizationName, normalizedEmail));

        List<RecoveryKey> recoveryKeys = recoveryKeyRepository.findAllByUserAndUsedFalse(user);
        for (RecoveryKey recoveryKey : recoveryKeys) {
            if (passwordEncoder.matches(rawRecoveryKey, recoveryKey.getKeyHash())) {
                recoveryKey.setUsed(true);
                recoveryKeyRepository.save(recoveryKey);
                refreshTokenService.revokeAllRefreshTokens(user);
                recoveryRateLimitService.recordSuccessfulRecovery(normalizedOrganizationName, normalizedEmail);
                return passwordResetTokenService.issuePasswordResetToken(user).token();
            }
        }

        throw invalidRecoveryCredentials(normalizedOrganizationName, normalizedEmail);
    }

    /**
     * Resets a user's password using a previously issued password reset token.
     *
     * @param resetToken short-lived token issued after recovery-key verification
     * @param newPassword new raw password
     */
    @Transactional
    public void resetPassword(
            String resetToken,
            String newPassword
    ) {
        validateRequiredInput("resetToken", resetToken);
        validateRequiredInput("newPassword", newPassword);

        Claims claims;
        try {
            claims = passwordResetTokenService.extractValidatedPasswordResetClaims(resetToken);
        } catch (IllegalArgumentException exception) {
            throw new InvalidPasswordResetTokenException("Invalid password reset token");
        }

        UUID userId;
        UUID organizationId;
        UUID tokenId;
        try {
            tokenId = UUID.fromString(claims.getId());
            userId = UUID.fromString(claims.getSubject());
            organizationId = UUID.fromString(claims.get("org", String.class));
        } catch (Exception exception) {
            throw new InvalidPasswordResetTokenException("Invalid password reset token");
        }

        User user = userRepository.findByEmployeeIdAndOrganization_Id(userId, organizationId)
                .filter(User::isActive)
                .orElseThrow(() -> new InvalidPasswordResetTokenException("Invalid password reset token"));

        passwordResetTokenService.consumePasswordResetToken(tokenId, user);
        userService.changePassword(user, newPassword);
    }

    /**
     * Generates a plaintext recovery key to be shown once to the user.
     *
     * @return plaintext recovery key
     */
    private String generatePlaintextRecoveryKey() {
        return UUID.randomUUID().toString();
    }

    /**
     * Validates that a user reference is present and organization-scoped.
     *
     * @param user user to validate
     * @throws IllegalArgumentException if the user is invalid
     */
    private void validateUser(User user) {
        if (user == null
                || user.getEmployeeId() == null
                || user.getOrganization() == null
                || user.getOrganization().getId() == null) {
            throw new IllegalArgumentException("user must have a valid id and organization");
        }
    }

    /**
     * Validates that a required string argument contains non-blank text.
     *
     * @param fieldName name of the field being validated
     * @param value value to validate
     */
    private void validateRequiredInput(String fieldName, String value) {
        if (value == null || value.isBlank()) {
            throw new AuthenticationRequestException(fieldName + " must not be blank");
        }
    }

    /**
     * Normalizes an email address for lookup.
     *
     * @param email email address to normalize
     * @return normalized email
     */
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Creates a generic failure used for invalid recovery lookups or keys.
     *
     * @return exception with a non-enumerating message
     */
    private InvalidCredentialsException invalidRecoveryCredentials(
            String organizationName,
            String email
    ) {
        recoveryRateLimitService.recordFailedRecovery(organizationName, email);
        return new InvalidCredentialsException("Invalid recovery credentials");
    }
}
