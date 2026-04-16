package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

/**
 * Response payload returned after successful authentication or token refresh.
 *
 * @param accessToken short-lived JWT access token
 * @param refreshToken opaque refresh token used for rotation
 * @param accessTokenExpiresAt expiration timestamp for the access token
 * @param refreshTokenExpiresAt expiration timestamp for the refresh token
 * @param username authenticated user identifier
 * @param role role assigned to the authenticated user
 */
@Schema(description = "Response payload returned after successful authentication or refresh.")
public record LoginResponse(
        @Schema(description = "Short-lived JWT access token.", example = "eyJhbGciOiJIUzI1NiJ9...")
        String accessToken,

        @Schema(description = "Opaque refresh token used for rotation.", example = "rt_1234567890abcdefghijklmnopqrstuvwxyz")
        String refreshToken,

        @Schema(description = "Expiration timestamp for the access token.", example = "2026-04-03T12:30:00")
        LocalDateTime accessTokenExpiresAt,

        @Schema(description = "Expiration timestamp for the refresh token.", example = "2026-04-10T12:00:00")
        LocalDateTime refreshTokenExpiresAt,

        @Schema(description = "Identified username of the authenticated user.", example = "Knut Knudsen")
        String username,

        @Schema(description = "Role assigned to the authenticated user.", example = "PUPIL")
        SystemRole role
) {
}
