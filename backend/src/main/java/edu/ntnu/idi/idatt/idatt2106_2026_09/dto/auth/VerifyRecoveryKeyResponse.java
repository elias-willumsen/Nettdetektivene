package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Represents the result of a recovery key verification request.
 *
 * @param resetToken short-lived token proving successful recovery-key verification
 */
@Schema(description = "Response payload containing a short-lived token for password reset.")
public record VerifyRecoveryKeyResponse(
        @Schema(description = "Short-lived token proving successful recovery-key verification.", example = "eyJhbGciOiJIUzI1NiJ9...")
        String resetToken
) {
}
