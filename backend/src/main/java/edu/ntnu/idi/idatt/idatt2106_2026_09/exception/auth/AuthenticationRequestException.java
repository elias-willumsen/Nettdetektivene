package edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth;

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
