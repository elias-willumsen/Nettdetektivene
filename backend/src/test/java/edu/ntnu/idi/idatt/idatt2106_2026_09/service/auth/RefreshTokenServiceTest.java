package edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.InvalidRefreshTokenException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.auth.RefreshToken;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.auth.RefreshTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link RefreshTokenService}.
 * Focuses on token validation, rotation, revocation, and repository interactions.
 */
@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private RefreshTokenService refreshTokenService;

    /**
     * Configures a deterministic refresh-token lifetime for the tests.
     */
    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(refreshTokenService, "refreshTokenExpirationMs", 7_200_000L);
    }

    /**
     * Ensures issuing a refresh token persists a hashed server-side value
     * and returns the plaintext token once.
     */
    @Test
    void issueRefreshTokenShouldPersistHashedToken() {
        User user = user();
        when(passwordEncoder.encode(any())).thenReturn("encoded-token");

        RefreshTokenService.IssuedRefreshToken issuedToken = refreshTokenService.issueRefreshToken(user);

        assertThat(issuedToken.token()).contains(".");
        assertThat(issuedToken.expiresAt()).isAfter(LocalDateTime.now().plusHours(1));
        verify(passwordEncoder).encode(issuedToken.token().substring(issuedToken.token().indexOf('.') + 1));
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    /**
     * Ensures validation succeeds only when a non-revoked, non-expired token hash matches.
     */
    @Test
    void validateRefreshTokenShouldReturnMatchingPersistedToken() {
        RefreshToken refreshToken = refreshToken("hash-1");
        UUID tokenId = UUID.randomUUID();
        refreshToken.setId(tokenId);
        when(refreshTokenRepository.findByIdAndRevokedFalseAndExpiresAtAfter(any(), any()))
                .thenReturn(java.util.Optional.of(refreshToken));
        when(passwordEncoder.matches("secret-value", "hash-1")).thenReturn(true);

        RefreshToken result = refreshTokenService.validateRefreshToken(tokenId + ".secret-value");

        assertThat(result).isSameAs(refreshToken);
    }

    /**
     * Ensures validation rejects blank or non-matching token inputs.
     */
    @Test
    void validateRefreshTokenShouldRejectUnknownToken() {
        UUID tokenId = UUID.randomUUID();
        when(refreshTokenRepository.findByIdAndRevokedFalseAndExpiresAtAfter(any(), any()))
                .thenReturn(java.util.Optional.of(refreshToken("hash-1")));
        when(passwordEncoder.matches("secret-value", "hash-1")).thenReturn(false);

        assertThatThrownBy(() -> refreshTokenService.validateRefreshToken(tokenId + ".secret-value"))
                .isInstanceOf(InvalidRefreshTokenException.class)
                .hasMessage("Invalid refresh token");
    }

    /**
     * Ensures rotation revokes the current token before issuing a replacement.
     */
    @Test
    void rotateValidatedRefreshTokenShouldRevokeCurrentTokenAndIssueReplacement() {
        User user = user();
        RefreshToken refreshToken = refreshToken("hash-1");
        refreshToken.setUser(user);
        when(passwordEncoder.encode(any())).thenReturn("encoded-token");

        RefreshTokenService.IssuedRefreshToken result =
                refreshTokenService.rotateValidatedRefreshToken(refreshToken);

        assertThat(refreshToken.isRevoked()).isTrue();
        assertThat(refreshToken.getRevokedAt()).isNotNull();
        assertThat(result.token()).isNotBlank();
        verify(refreshTokenRepository).save(refreshToken);
        verify(refreshTokenRepository, times(2)).save(any(RefreshToken.class));
    }

    /**
     * Ensures revoking all tokens marks each active token as revoked and persists the batch.
     */
    @Test
    void revokeAllRefreshTokensShouldMarkAllActiveTokensAsRevoked() {
        User user = user();
        RefreshToken first = refreshToken("hash-1");
        RefreshToken second = refreshToken("hash-2");
        when(refreshTokenRepository.findAllByUserAndRevokedFalseAndExpiresAtAfter(any(), any()))
                .thenReturn(List.of(first, second));

        refreshTokenService.revokeAllRefreshTokens(user);

        assertThat(first.isRevoked()).isTrue();
        assertThat(second.isRevoked()).isTrue();
        verify(refreshTokenRepository).saveAll(List.of(first, second));
    }

    /**
     * Creates a persisted user fixture.
     *
     * @return user fixture
     */
    private User user() {
        User user = new User();
        ReflectionTestUtils.setField(user, "username", "testOscar");
        return user;
    }

    /**
     * Creates an active refresh token fixture.
     *
     * @param hash stored token hash
     * @return refresh token fixture
     */
    private RefreshToken refreshToken(String hash) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setTokenHash(hash);
        refreshToken.setExpiresAt(LocalDateTime.now().plusDays(1));
        refreshToken.setRevoked(false);
        return refreshToken;
    }
}
