package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.management;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.PasswordPolicy;
import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.ValidationConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

/**
 * Represents the request payload used by an administrator
 * to create a new user inside their school.
 *
 * @param firstName user's first name
 * @param lastName user's last name
 * @param username user's username
 * @param password raw password for the new user
 * @param role role to assign to the new user
 */
@Schema(description = "Request payload for creating a new user inside the authenticated school.")
public record CreateUserRequest(
        @Schema(description = "User's first name.", example = "Maria")
        @NotBlank
        @Size(max = ValidationConstants.GEN_NAME_MAX)
        String firstName,

        @Schema(description = "User's last name.", example = "Olsen")
        @NotBlank
        @Size(max = ValidationConstants.GEN_NAME_MAX)
        String lastName,

        @Schema(description = "User's username.", example = "okmartin")
        @NotBlank
        @Size(max = ValidationConstants.USERNAME_MAX)
        String username,

        @Schema(description = "Raw password for the new user.", example = "Sup3rSecret!")
        @NotBlank
        @Size(min = 8, max = 255)
        @Pattern(regexp = PasswordPolicy.REGEX, message = PasswordPolicy.MESSAGE)
        String password,

        @Schema(description = "Role to assign to the new user.", example = "STAFF")
        @NotNull
        SystemRole role
) {
}
