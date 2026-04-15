package edu.ntnu.idi.idatt.internal_control_system.exception.auth;

/**
 * Exception thrown when authentication credentials are invalid.
 */
public class InvalidCredentialsException extends RuntimeException {

    /**
     * Creates a new invalid credentials exception.
     *
     * @param message exception message
     */
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
