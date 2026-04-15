package edu.ntnu.idi.idatt.internal_control_system.exception.auth;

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
