package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Response payload returned after a completed registration attempt.
 *
 * @param message result message back to UI
 */
@Schema(description = "Response payload returned after successful registration.")
public record RegisterResponse(
        @Schema(description = "Result message indicating the outcome of the registration attempt.", example = "Registration successful")
        String message
) {
}