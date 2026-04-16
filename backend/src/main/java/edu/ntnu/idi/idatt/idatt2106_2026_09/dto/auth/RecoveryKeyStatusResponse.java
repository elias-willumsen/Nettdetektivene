package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Represents recovery-key status for the authenticated user.
 *
 * @param totalKeys total number of keys in the current set
 * @param unusedKeys number of keys that are still available
 * @param usedKeys number of keys that have already been consumed
 */
@Schema(description = "Status summary for the authenticated user's current recovery-key set.")
public record RecoveryKeyStatusResponse(
        @Schema(description = "Total number of keys in the current recovery-key set.", example = "5")
        int totalKeys,
        @Schema(description = "Number of keys that remain unused.", example = "3")
        int unusedKeys,
        @Schema(description = "Number of keys from the current set that have already been used.", example = "2")
        int usedKeys
) {
}
