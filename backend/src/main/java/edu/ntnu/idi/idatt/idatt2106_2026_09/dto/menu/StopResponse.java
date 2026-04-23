package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.menu;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * Response payload after StopRequest is sent.
 * Contains the stops, and whether the stop is locked or not.
 *
 * @param stop
 * @param locked
 */
@Schema(description = "Response payload contain UUID of stop and whether a stop is locked or unlocked")
public record StopResponse(
        @Schema(description = "UUID of stops available for a user", example = "3E871AF40F9643F78A5C72968D747E4D")
        UUID stop,
        @Schema(description = "Boolean is true if the stop is locked, and false when unlocked")
        boolean locked
) {
  public StopResponse() {}
}
