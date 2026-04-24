package edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom;

/**
 * Thrown when a referenced user cannot be found by username.
 */
public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String username) {
        super("User not found: " + username);
    }
}
