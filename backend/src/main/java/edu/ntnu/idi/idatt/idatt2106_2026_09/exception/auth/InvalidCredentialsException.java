package edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth;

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
