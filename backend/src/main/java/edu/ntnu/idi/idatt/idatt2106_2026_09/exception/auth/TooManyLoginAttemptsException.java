package edu.ntnu.idi.idatt.internal_control_system.exception.auth;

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
