package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.stopPoint;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Response payload after StopRequest is sent.
 * Contains the stops, and whether the stop is locked or not.
 *
 * @param title    Name of the stop.
 * @param assetUrl URL of asset, should be an image.
 * @param locked   Boolean describing if the stop is open or not.
 */
@Schema(description = "Response payload contain UUID of stop and whether a stop is locked or unlocked")
public record StopPointResponseStripped(
        @Schema(description = "Title of the stop")
        String title,
        @Schema(description = "URL of asset in relation to the root folder")
        String assetUrl,
        @Schema(description = "Boolean is true if the stop is locked, and false when unlocked")
        boolean locked
) { }
