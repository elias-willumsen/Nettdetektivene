package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.avatar;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * Current avatar state for the authenticated user.
 *
 * @param gender selected gender toggle value
 * @param skinColor selected skin color
 * @param hairColor selected hair color
 * @param eyeColor selected eye color
 * @param clothingColor selected clothing color
 * @param displayName selected display name
 * @param equippedObjectKey currently equipped object key, if any
 * @param objects available object options for the editor
 */
@Schema(description = "Response payload returned after successful avatar customisation.")
public record AvatarResponse(

        @Schema(description = "User's gender.", example = "male")
        String gender,

        @Schema(description = "User's skin color.", example = "brown")
        String skinColor,

        @Schema(description = "User's hair color.", example = "black")
        String hairColor,

        @Schema(description = "User's eye color.", example = "blue")
        String eyeColor,

        @Schema(description = "User's clothing color.", example = "red")
        String clothingColor,

        @Schema(description = "User's display name.", example = "Hatt")
        String displayName,

        @Schema(description = "Currently equipped object key, if any.", example = "hat")
        String equippedObjectKey,

        @Schema(description = "List of available avatar objects.")
        List<AvatarObjectOptionResponse> objects
) {
}