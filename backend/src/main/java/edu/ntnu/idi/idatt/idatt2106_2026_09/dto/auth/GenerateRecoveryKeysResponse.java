package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * Represents the plaintext recovery keys returned once after generation.
 *
 * @param recoveryKeys generated plaintext recovery keys
 */
@Schema(description = "Response payload containing newly generated plaintext recovery keys.")
public record GenerateRecoveryKeysResponse(
        @Schema(
                description = "Generated plaintext recovery keys. These values are only returned once.",
                example = "[\"A1B2-C3D4\", \"E5F6-G7H8\"]"
        )
        List<String> recoveryKeys
) {
}
