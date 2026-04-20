package edu.ntnu.idi.idatt.idatt2106_2026_09.service.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game.GameSessionNotFoundException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.GameSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link GameSessionStore}.
 */
class GameSessionStoreTest {

    private GameSessionStore store;

    @BeforeEach
    void setUp() {
        store = new GameSessionStore();
    }

    @Test
    void createSession_shouldReturnSessionWithId() {
        GameSession session = store.createSession();

        assertNotNull(session);
        assertNotNull(session.getId());
    }

    @Test
    void createSession_shouldStoreSoItCanBeRetrieved() {
        GameSession created = store.createSession();

        GameSession retrieved = store.getSession(created.getId());

        assertEquals(created.getId(), retrieved.getId());
    }

    @Test
    void createSession_eachCallShouldReturnDistinctSession() {
        GameSession first  = store.createSession();
        GameSession second = store.createSession();

        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void getSession_withUnknownId_shouldThrowGameSessionNotFoundException() {
        UUID unknownId = UUID.randomUUID();

        assertThrows(GameSessionNotFoundException.class,
                () -> store.getSession(unknownId));
    }

    @Test
    void getSession_exceptionMessage_shouldContainSessionId() {
        UUID unknownId = UUID.randomUUID();

        GameSessionNotFoundException ex = assertThrows(GameSessionNotFoundException.class,
                () -> store.getSession(unknownId));

        assertTrue(ex.getMessage().contains(unknownId.toString()));
    }

    @Test
    void removeSession_shouldMakeSessionUnavailable() {
        GameSession session = store.createSession();
        UUID id = session.getId();

        store.removeSession(id);

        assertThrows(GameSessionNotFoundException.class,
                () -> store.getSession(id));
    }

    @Test
    void removeSession_withUnknownId_shouldNotThrow() {
        assertDoesNotThrow(() -> store.removeSession(UUID.randomUUID()));
    }
}
