package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.avatar;

/**
 * Object item shown in the avatar editor.
 *
 * @param key stable frontend/backend identifier
 * @param name display label
 * @param unlocked whether the user has unlocked the item
 * @param equipped whether the item is currently equipped
 */
public record AvatarObjectOptionResponse(
        String key,
        String name,
        boolean unlocked,
        boolean equipped
) {
}