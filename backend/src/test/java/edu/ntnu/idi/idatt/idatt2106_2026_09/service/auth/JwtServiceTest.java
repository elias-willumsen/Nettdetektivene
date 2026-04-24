package edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link JwtService}.
 * Verifies token issuance, required claims, and defensive validation behavior.
 */
class JwtServiceTest {

    /**
     * Ensures issued tokens contain the expected subject and roles claims.
     */
    @Test
    void issueAccessTokenShouldEmbedExpectedClaims() {
        JwtService jwtService = new JwtService("12345678901234567890123456789012", 900000);
        User user = user("TEACHER");

        JwtService.JwtToken jwtToken = jwtService.issueAccessToken(user);

        assertThat(jwtService.isTokenValid(jwtToken.token())).isTrue();
        assertThat(jwtService.extractSubject(jwtToken.token())).isEqualTo(user.getUsername());
        assertThat(jwtService.extractRole(jwtToken.token())).isEqualTo("TEACHER");
    }


    /**
     * Ensures password reset tokens are valid and restricted to the password-reset purpose.
     */
    @Test
    void issuePasswordResetTokenShouldEmbedResetPurpose() {
        JwtService jwtService = new JwtService("12345678901234567890123456789012", 900000);
        User user = user("TEACHER");
        UUID tokenId = UUID.randomUUID();

        JwtService.JwtToken jwtToken = jwtService.issuePasswordResetToken(user, tokenId);

        assertThat(jwtService.isTokenValid(jwtToken.token())).isTrue();
        assertThat(jwtService.extractValidatedPasswordResetClaims(jwtToken.token()).getSubject())
                .isEqualTo(user.getUsername());
        assertThat(jwtService.extractValidatedPasswordResetClaims(jwtToken.token()).getId())
                .isEqualTo(tokenId.toString());
    }

    /**
     * Ensures service construction fails when the configured secret is too short.
     */
    @Test
    void constructorShouldRejectShortSecret() {
        assertThatThrownBy(() -> new JwtService("short-secret", 900000))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("JWT secret must be at least 32 characters long");
    }

    /**
     * Ensures token issuance rejects users without the required identifiers.
     */
    @Test
    void issueAccessTokenShouldRejectInvalidUser() {
        JwtService jwtService = new JwtService("12345678901234567890123456789012", 900000);

        assertThatThrownBy(() -> jwtService.issueAccessToken(new User()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("user must have a valid username");
    }

    /**
     * Creates a persisted user fixture.
     *
     * @param roleName granted role
     * @return user fixture
     */
    private User user(String roleName) {
        SystemRole role = SystemRole.valueOf(roleName);

        User user = new User();
        ReflectionTestUtils.setField(user, "username", "testOscar");
        user.setRole(role);
        return user;
    }
}
