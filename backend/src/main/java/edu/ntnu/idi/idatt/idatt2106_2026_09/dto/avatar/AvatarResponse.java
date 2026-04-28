package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.avatar;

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
public record AvatarResponse(
        String gender,
        String skinColor,
        String hairColor,
        String eyeColor,
        String clothingColor,
        String displayName,
        String equippedObjectKey,
        List<AvatarObjectOptionResponse> objects
) {
}