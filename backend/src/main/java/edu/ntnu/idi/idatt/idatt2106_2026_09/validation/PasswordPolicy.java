package edu.ntnu.idi.idatt.idatt2106_2026_09.validation;

/**
 * Shared password-validation rules for user credential creation and rotation flows.
 */
public final class PasswordPolicy {

    public static final String REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,255}$";
    public static final String MESSAGE = "must be 8-255 characters and include uppercase, lowercase, and a number";

    private PasswordPolicy() {
    }
}
