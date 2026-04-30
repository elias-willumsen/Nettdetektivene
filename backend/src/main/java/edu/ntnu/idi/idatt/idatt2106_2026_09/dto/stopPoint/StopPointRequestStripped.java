package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.stopPoint;

import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.ValidationConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload representing the stops a user have available.
 *
 * @param username String with the username. Should only be used by authorized users.
 */
@Schema(description = "Requests stops that are available on a given user")
public record StopPointRequestStripped(
        @Schema(description = "User connected to the stops", example = "example_user")
        @NotBlank
        @Size(max = ValidationConstants.USERNAME_MAX)
        String username
) { }
