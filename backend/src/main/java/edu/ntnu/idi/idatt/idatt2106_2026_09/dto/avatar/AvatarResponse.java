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
 * @param score xp score derived from completed levels
 * @param currentLevel current player level derived from xp score
 * @param xpToNextLevel remaining xp to reach the next level
 * @param xpProgressPercent progress percentage within the current level
 * @param nextRewardKey next accessory reward key, if any
 * @param nextRewardLevel level required to unlock the next reward, if any
 * @param stopProgress progress summary per stop point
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

        @Schema(description = "Current XP score derived from completed levels.", example = "345")
        int score,

        @Schema(description = "Current level derived from XP.", example = "2")
        int currentLevel,

        @Schema(description = "XP remaining until the next level.", example = "230")
        int xpToNextLevel,

        @Schema(description = "Progress percentage within the current level.", example = "64")
        int xpProgressPercent,

        @Schema(description = "Accessory key for the next reward, if any.", example = "glasses")
        String nextRewardKey,

        @Schema(description = "Level required for the next reward, if any.", example = "3")
        Integer nextRewardLevel,

        @Schema(description = "Per-stop progress summary.")
        List<AvatarStopProgressResponse> stopProgress,

        @Schema(description = "List of available avatar objects.")
        List<AvatarObjectOptionResponse> objects
) {
}