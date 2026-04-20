package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.auth.RefreshToken;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Repository tests for {@link RefreshTokenRepository}.
 * Verifies filtering of active, revoked, and expired refresh tokens.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class RefreshTokenRepositoryTest {

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Verifies that only non-revoked and non-expired tokens are returned for a user.
     */
    @Test
    void findAllByUserAndRevokedFalseAndExpiresAtAfterReturnsOnlyActiveTokensForUser() {
        User user = saveUser();
        LocalDateTime now = LocalDateTime.now();
        saveRefreshToken(user, now.plusHours(1), false);
        saveRefreshToken(user, now.minusHours(1), false);
        saveRefreshToken(user, now.plusHours(1), true);

        assertThat(refreshTokenRepository.findAllByUserAndRevokedFalseAndExpiresAtAfter(user, now))
                .hasSize(1);
    }

    /**
     * Verifies that the global active-token query excludes revoked and expired tokens.
     */
    @Test
    void findAllByRevokedFalseAndExpiresAtAfterReturnsOnlyGlobalActiveTokens() {
        User user = saveUser();
        LocalDateTime now = LocalDateTime.now();
        RefreshToken activeToken = saveRefreshToken(user, now.plusHours(1), false);
        saveRefreshToken(user, now.minusHours(1), false);

        assertThat(refreshTokenRepository.findAllByRevokedFalseAndExpiresAtAfter(now))
                .containsExactly(activeToken);
    }

    /**
     * Persists a test user with an organization and a single role.
     *
     * @return persisted user
     */
    private User saveUser() {
        SystemRole role = SystemRole.PUPIL;
        User user = new User();
        ReflectionTestUtils.setField(user, "username", "testOscar");
        user.setPasswordHash("hash");
        user.setFirstName("Test");
        user.setLastName("User");
        user.setActive(true);
        user.setRole(role);
        return userRepository.saveAndFlush(user);
    }

    /**
     * Persists a refresh token for the given user.
     *
     * @param user owning user
     * @param expiresAt token expiration timestamp
     * @param revoked whether the token is revoked
     * @return persisted refresh token
     */
    private RefreshToken saveRefreshToken(User user, LocalDateTime expiresAt, boolean revoked) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setId(UUID.randomUUID());
        refreshToken.setUser(user);
        refreshToken.setTokenHash("hash-" + UUID.randomUUID());
        refreshToken.setExpiresAt(expiresAt);
        refreshToken.setRevoked(revoked);
        if (revoked) {
            refreshToken.setRevokedAt(LocalDateTime.now());
        }
        return refreshTokenRepository.saveAndFlush(refreshToken);
    }
}
