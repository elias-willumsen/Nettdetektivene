package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.avatar;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Progress summary for one stop point on the profile page.
 *
 * @param title stop point title from the database
 * @param completedLevels number of completed levels for the stop point
 * @param totalLevels total number of levels for the stop point
 */
@Schema(description = "Progress summary for a stop point shown on the profile page.")
public record AvatarStopProgressResponse(
        @Schema(description = "Stop point title.", example = "Nyhetskvartalet")
        String title,

        @Schema(description = "Number of completed levels at this stop point.", example = "2")
        int completedLevels,

        @Schema(description = "Total number of levels at this stop point.", example = "3")
        int totalLevels
) {
}