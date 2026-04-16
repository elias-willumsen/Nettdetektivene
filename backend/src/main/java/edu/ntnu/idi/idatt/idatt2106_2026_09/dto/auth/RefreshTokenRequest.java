package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Represents a request containing a refresh token used to rotate access tokens
 * or terminate sessions.
 *
 * @param refreshToken refresh token submitted by the client
 */
@Schema(description = "Request payload containing a refresh token for session rotation or logout.")
public record RefreshTokenRequest(
        @Schema(description = "Refresh token submitted by the client.", example = "rt_1234567890abcdefghijklmnopqrstuvwxyz")
        @NotBlank
        @Size(min = 20, max = 500)
        String refreshToken
) {
}
