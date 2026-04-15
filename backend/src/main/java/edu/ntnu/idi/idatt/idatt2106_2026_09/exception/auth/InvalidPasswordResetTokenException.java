package edu.ntnu.idi.idatt.internal_control_system.exception.auth;

/**
 * Thrown when a password reset token is invalid, expired, or does not represent
 * a valid password-recovery verification flow.
 */
public class InvalidPasswordResetTokenException extends RuntimeException {

    public InvalidPasswordResetTokenException(String message) {
        super(message);
    }
}
