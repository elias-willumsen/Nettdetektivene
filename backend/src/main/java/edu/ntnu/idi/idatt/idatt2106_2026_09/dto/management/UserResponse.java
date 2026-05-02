package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.management;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Represents user data returned from user management endpoints.
 *
 * @param firstName user's first name
 * @param lastName user's last name
 * @param username user's username
 * @param active whether the user account is active
 * @param schoolId school identifier for the user
 * @param role assigned role
 * @param createdAt timestamp when the user account was created
 */
@Schema(description = "Response payload representing a user in the school.")
public record UserResponse(
        @Schema(description = "User's first name.", example = "Maria")
        String firstName,

        @Schema(description = "User's last name.", example = "Olsen")
        String lastName,

        @Schema(description = "User's username.", example = "okmartin")
        String username,

        @Schema(description = "Whether the user account is active.", example = "true")
        boolean active,

        @Schema(description = "Identifier of the user's school.", example = "9c858901-8a57-4791-81fe-4c455b099bc9")
        UUID schoolId,

        @Schema(description = "Assigned role for the user.", example = "PUPIL")
        SystemRole role,

        @Schema(description = "Timestamp when the user account was created.")
        LocalDateTime createdAt
) {
}
