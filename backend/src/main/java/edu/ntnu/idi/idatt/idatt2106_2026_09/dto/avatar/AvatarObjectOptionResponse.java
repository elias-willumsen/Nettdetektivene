package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.avatar;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Object item shown in the avatar editor.
 *
 * @param key stable frontend/backend identifier
 * @param name display label
 * @param unlocked whether the user has unlocked the item
 * @param equipped whether the item is currently equipped
 */
@Schema(description = "Response payload returned after successfully fetching avatar assets.")
public record AvatarObjectOptionResponse(
        @Schema(description = "Unique identifier for the object.", example = "hat")
        String key,

        @Schema(description = "Display name of the object.", example = "Hatt")
        String name,

        @Schema(description = "Whether the object is currently equipped.", example = "false")
        boolean unlocked,

        @Schema(description = "Whether the object is currently equipped.", example = "false")
        boolean equipped
) {
}