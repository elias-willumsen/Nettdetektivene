package edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.TooManyLoginAttemptsException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link InMemoryLoginRateLimitService}.
 * Verifies brute-force protection thresholds and state reset behavior.
 */
class InMemoryLoginRateLimitServiceTest {

    /**
     * Ensures repeated failures eventually block further login attempts for the same key.
     */
    @Test
    void checkLoginAllowedShouldBlockAfterThresholdIsReached() {
        InMemoryLoginRateLimitService service = new InMemoryLoginRateLimitService();

        for (int attempt = 0; attempt < 5; attempt++) {
            service.recordFailedLogin("okmartin");
        }

        assertThatThrownBy(() -> service.checkLoginAllowed("okmartin"))
                .isInstanceOf(TooManyLoginAttemptsException.class)
                .hasMessage("Too many login attempts. Please try again later.");
    }

    /**
     * Ensures a successful login clears the accumulated failure state.
     */
    @Test
    void recordSuccessfulLoginShouldClearExistingFailures() {
        InMemoryLoginRateLimitService service = new InMemoryLoginRateLimitService();
        service.recordFailedLogin("okmartin");
        service.recordSuccessfulLogin("okmartin");

        assertThatCode(() -> service.checkLoginAllowed("okmartin"))
                .doesNotThrowAnyException();
    }
}
