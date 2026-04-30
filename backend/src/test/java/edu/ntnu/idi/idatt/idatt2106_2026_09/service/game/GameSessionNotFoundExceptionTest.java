package edu.ntnu.idi.idatt.idatt2106_2026_09.service.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game.GameSessionNotFoundException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link GameSessionNotFoundException}.
 */
class GameSessionNotFoundExceptionTest {

    /**
     * Ensures the exception message contains the session ID.
     */
    @Test
    void constructor_shouldSetMessageContainingSessionId() {
        String sessionId = "abc-123";

        GameSessionNotFoundException ex = new GameSessionNotFoundException(sessionId);

        assertTrue(ex.getMessage().contains(sessionId));
    }

    /**
     * Ensures the exception is a {@link RuntimeException}.
     */
    @Test
    void constructor_shouldProduceRuntimeException() {
        GameSessionNotFoundException ex = new GameSessionNotFoundException("any-id");

        assertInstanceOf(RuntimeException.class, ex);
    }
}
