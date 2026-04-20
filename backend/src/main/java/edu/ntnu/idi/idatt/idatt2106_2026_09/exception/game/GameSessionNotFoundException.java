package edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a game session cannot be found for the given identifier.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class GameSessionNotFoundException extends RuntimeException {

    public GameSessionNotFoundException(String sessionId) {
        super("Game session not found: " + sessionId);
    }
}