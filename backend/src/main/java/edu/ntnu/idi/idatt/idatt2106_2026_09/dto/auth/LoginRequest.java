package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.ValidationConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload representing authentication credentials submitted during login.
 *
 * @param username user login identifier within the school
 * @param password raw password submitted by the client
 */
@Schema(description = "Request payload containing school-specific user login credentials.")
public record LoginRequest(

        @Schema(description = "Username of the user logging in.", example = "Knut Knudsen")
        @NotBlank
        @Size(max = ValidationConstants.USERNAME_MAX)
        String username,

        @Schema(description = "Raw password submitted by the client.", example = "Sup3rSecret!")
        @NotBlank
        @Size(min = 8, max = 255)
        String password
) {
}
