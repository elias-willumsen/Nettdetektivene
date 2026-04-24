package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.PasswordPolicy;
import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.ValidationConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request payload for account registration.
 *
 * @param username requested username
 * @param password plain text password to hash before persistence
 * @param firstName user's first name
 * @param lastName user's last name
 * @param role selected system role
 * @param schools school names the user belongs to, separated with comma
 */
public record RegisterRequest(
        @NotBlank
        @Size(max = ValidationConstants.USERNAME_MAX)
        String username,

        @NotBlank
        @Pattern(regexp = PasswordPolicy.REGEX, message = PasswordPolicy.MESSAGE)
        String password,

        @NotBlank
        @Size(max = ValidationConstants.GEN_NAME_MAX)
        String firstName,

        @NotBlank
        @Size(max = ValidationConstants.GEN_NAME_MAX)
        String lastName,

        @NotNull
        SystemRole role,

        @NotBlank
        @Size(max = 500)
        String schools
) {
}