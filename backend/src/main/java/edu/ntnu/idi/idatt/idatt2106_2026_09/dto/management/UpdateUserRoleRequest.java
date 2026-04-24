package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.management;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * Request payload for updating a user's fixed role.
 *
 * @param role new role to assign
 */
@Schema(description = "Request payload for updating a user's role.")
public record UpdateUserRoleRequest(
        @NotNull
        @Schema(description = "Role to assign to the user.", example = "TEACHER")
        SystemRole role
) {
}
