package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.PasswordPolicy;
import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.ValidationConstants;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "Request payload containing user-related registration fields.")
public record RegisterRequest(
        @NotBlank
        @Size(max = ValidationConstants.USERNAME_MAX)
        @Schema(description = "Username for the new user.", example = "okmartin")
        String username,

        @NotBlank
        @Pattern(regexp = PasswordPolicy.REGEX, message = PasswordPolicy.MESSAGE)
        @Schema(description = "Raw password for the new user.", example = "!")
        String password,

        @NotBlank
        @Size(max = ValidationConstants.GEN_NAME_MAX)
        @Schema(description = "User's first name.", example = "Ola")
        String firstName,

        @NotBlank
        @Size(max = ValidationConstants.GEN_NAME_MAX)
        @Schema(description = "User's last name.", example = "Nordmann")
        String lastName,

        @NotNull
        @Schema(description = "Role to assign to the new user.", example = "TEACHER")
        SystemRole role,

        @NotBlank
        @Size(max = 500)
        @Schema(description = "Comma-separated list of school names the user belongs to.", example = "NTNU,NTNU-IT")
        String schools
) {
}