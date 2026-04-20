package edu.ntnu.idi.idatt.idatt2106_2026_09.service.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game.GameSessionNotFoundException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.GameSession;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory store for active game sessions.
 *
 * <p>Each student gets exactly one active session identified by a UUID.
 * The store uses a {@link ConcurrentHashMap} to safely handle concurrent
 * requests from multiple students.</p>
 *
 * <p>This implementation is INTENTIONALLY SIMPLE for the MVP sprint.
 * It can be replaced with a JPA-backed repository in a future sprint
 * without changing the {@link GameEngine} or controller.</p>
 */
@Component
public class GameSessionStore {

    private final Map<UUID, GameSession> sessions = new ConcurrentHashMap<>();

    /**
     * Creates and stores a new game session, returning it to the caller.
     *
     * @return the newly created {@link GameSession}
     */
    public GameSession createSession() {
        GameSession session = new GameSession();
        sessions.put(session.getId(), session);
        return session;
    }

    /**
     * Retrieves an existing session by its UUID.
     *
     * @param id the session UUID
     * @return the matching {@link GameSession}
     * @throws GameSessionNotFoundException if no session exists for the given ID
     */
    public GameSession getSession(UUID id) {
        GameSession session = sessions.get(id);
        if (session == null) {
            throw new GameSessionNotFoundException(id.toString());
        }
        return session;
    }

    /**
     * Removes a session from the store, e.g. after game completion.
     *
     * @param id the session UUID to remove
     */
    public void removeSession(UUID id) {
        sessions.remove(id);
    }
}
