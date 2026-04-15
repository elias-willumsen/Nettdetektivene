package edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth;

/**
 * Exception thrown when login attempts exceed
 * allowed thresholds within a time window.
 */
public class TooManyLoginAttemptsException extends RuntimeException {

    /**
     * Creates a new too-many-login-attempts exception.
     *
     * @param message exception message
     */
    public TooManyLoginAttemptsException(String message) {
        super(message);
    }
}
