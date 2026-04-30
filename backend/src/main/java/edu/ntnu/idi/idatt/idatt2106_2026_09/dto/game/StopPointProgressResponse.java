package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * Response DTO for the persisted progress of one stop point.
 *
 * @param stopPointIndex zero-based stop point index used by frontend task requests
 * @param sequenceNumber one-based display/order number
 * @param name stop point name
 * @param unlocked whether the pupil may enter this stop point
 * @param completed whether all tasks in this stop point are completed
 * @param tasks persisted progress for the stop point's tasks
 */
@Schema(description = "Response payload after successful stop point persistence.")
public record StopPointProgressResponse(

        @Schema(description = "Zero-based index of the stop point.", example = "0")
        int stopPointIndex,

        @Schema(description = "One-based display/order number.", example = "1")
        int sequenceNumber,

        @Schema(description = "Stop point name.", example = "First Stop Point")
        String name,

        @Schema(description = "Whether the pupil may enter this stop point.", example = "true")
        boolean unlocked,

        @Schema(description = "Whether all tasks in this stop point are completed.", example = "false")
        boolean completed,

        @Schema(description = "Progress for each task in this stop point.")
        List<TaskProgressResponse> tasks
) {
}
