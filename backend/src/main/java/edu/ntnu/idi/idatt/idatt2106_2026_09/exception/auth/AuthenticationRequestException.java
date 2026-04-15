package edu.ntnu.idi.idatt.internal_control_system.exception.auth;

/**
 * Exception thrown when an authentication request is malformed or incomplete.
 */
public class AuthenticationRequestException extends RuntimeException {

    /**
     * Creates a new authentication request exception.
     *
     * @param message exception message
     */
    public AuthenticationRequestException(String message) {
        super(message);
    }
}
