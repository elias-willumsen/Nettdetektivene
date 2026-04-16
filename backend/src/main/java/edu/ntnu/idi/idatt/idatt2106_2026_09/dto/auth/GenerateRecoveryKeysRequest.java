package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * Represents a request to generate a fresh set of account recovery keys.
 *
 * @param keyCount number of recovery keys to generate
 */
@Schema(description = "Request payload for generating a fresh set of account recovery keys.")
public record GenerateRecoveryKeysRequest(
        @Schema(description = "Number of recovery keys to generate.", example = "10")
        @Min(1)
        @Max(20)
        int keyCount
) {
}
