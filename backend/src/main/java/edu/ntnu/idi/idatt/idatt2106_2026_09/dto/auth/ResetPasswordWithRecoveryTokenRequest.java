package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.PasswordPolicy;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Represents a request to reset a password using a previously issued recovery reset token.
 *
 * @param resetToken short-lived token proving successful recovery-key verification
 * @param newPassword raw password that should replace the user's existing password
 */
@Schema(description = "Request payload for resetting a password with a recovery reset token.")
public record ResetPasswordWithRecoveryTokenRequest(
        @Schema(description = "Short-lived token issued after successful recovery-key verification.", example = "eyJhbGciOiJIUzI1NiJ9...")
        @NotBlank
        @Size(min = 20, max = 2000)
        String resetToken,

        @Schema(description = "New raw password for the user.", example = "Sup3rSecret!")
        @NotBlank
        @Size(min = 8, max = 255)
        @Pattern(regexp = PasswordPolicy.REGEX, message = PasswordPolicy.MESSAGE)
        String newPassword
) {
}
