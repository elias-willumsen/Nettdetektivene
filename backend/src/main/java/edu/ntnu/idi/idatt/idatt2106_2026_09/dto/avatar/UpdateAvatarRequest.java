package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.avatar;

/**
 * Request payload for saving the authenticated user's avatar state.
 *
 * @param gender selected gender toggle value
 * @param skinColor selected skin color
 * @param hairColor selected hair color
 * @param eyeColor selected eye color
 * @param clothingColor selected clothing color
 * @param displayName selected display name
 * @param equippedObjectKey equipped object key, or null to unequip
 */
public record UpdateAvatarRequest(
        String gender,
        String skinColor,
        String hairColor,
        String eyeColor,
        String clothingColor,
        String displayName,
        String equippedObjectKey
) {
}