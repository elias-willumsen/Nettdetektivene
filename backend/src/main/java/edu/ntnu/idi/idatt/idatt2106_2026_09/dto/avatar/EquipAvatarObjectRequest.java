package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.avatar;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request payload for equipping an avatar object.
 *
 * @param objectKey key for the object asset to equip
 */
@Schema(description = "Request payload containing an avatar object key.")
public record EquipAvatarObjectRequest(

        @Schema(description = "Key of the object asset to equip.", example = "hat")
        String objectKey
) {
}