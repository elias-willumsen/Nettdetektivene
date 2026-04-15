package edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth;

/**
 * Exception thrown when a refresh token is invalid, expired, or otherwise unusable.
 */
public class InvalidRefreshTokenException extends RuntimeException {

    /**
     * Creates a new invalid refresh token exception.
     *
     * @param message exception message
     */
    public InvalidRefreshTokenException(String message) {
        super(message);
    }
}
