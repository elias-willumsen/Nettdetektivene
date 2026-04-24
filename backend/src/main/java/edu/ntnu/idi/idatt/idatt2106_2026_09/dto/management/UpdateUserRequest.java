package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.management;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.ValidationConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Validation;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/**
 * Request payload for updating a user's profile information.
 * All fields are optional; only provided fields will be updated.
 *
 * @param firstName updated first name (optional)
 * @param lastName updated last name (optional)
 * @param username updated username (optional, must be unique within school)
 * @param role updated role assignment (optional)
 */
@Schema(description = "Request payload for updating a user's profile information.")
public record UpdateUserRequest(
        @Size(max = ValidationConstants.GEN_NAME_MAX)
        @Schema(description = "Updated first name.", example = "John")
        String firstName,

        @Size(max = ValidationConstants.GEN_NAME_MAX)
        @Schema(description = "Updated last name.", example = "Doe")
        String lastName,

        @Size(max = ValidationConstants.USERNAME_MAX)
        @Schema(description = "Updated username(must be unique within school).", example = "okmartin")
        String username,

        @Schema(description = "Updated role assignment.", example = "TEACHER")
        SystemRole role
) {
}
