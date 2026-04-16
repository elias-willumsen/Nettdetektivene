package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Represents a request to verify a recovery key for a specific user account.
 *
 * @param organizationName organization name the user belongs to
 * @param email email address of the user requesting recovery
 * @param recoveryKey plaintext recovery key submitted by the client
 */
@Schema(description = "Request payload for verifying a recovery key for a specific user account.")
public record VerifyRecoveryKeyRequest(
        @Schema(description = "Organization name the user belongs to.", example = "Acme")
        @NotBlank
        @Size(max = 100)
        String organizationName,

        @Schema(description = "Email address of the recovering user.", example = "maria@acme.no")
        @NotBlank
        @Email
        @Size(max = 254)
        String email,

        @Schema(description = "Plaintext recovery key submitted by the client.", example = "A1B2-C3D4")
        @NotBlank
        @Size(min = 8, max = 255)
        String recoveryKey
) {
}
