package edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth;

/**
 * Thrown when a password reset token is invalid, expired, or does not represent
 * a valid password-recovery verification flow.
 */
public class InvalidPasswordResetTokenException extends RuntimeException {

    public InvalidPasswordResetTokenException(String message) {
        super(message);
    }
}
