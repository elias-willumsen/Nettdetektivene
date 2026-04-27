package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.avatar;

/**
 * Request payload for equipping an avatar object.
 *
 * @param objectKey key for the object asset to equip
 */
public record EquipAvatarObjectRequest(
        String objectKey
) {
}