package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Response DTO for the persisted progress of one task.
 *
 * @param taskNumber one-based task number within the stop point
 * @param unlocked whether the pupil may attempt this task
 * @param completed whether the pupil has completed this task
 */
@Schema(description = "Response payload after successful task persistence.")
public record TaskProgressResponse(

        @Schema(description = "One-based task number within the stop point.", example = "1")
        int taskNumber,

        @Schema(description = "Whether the pupil may attempt this task.", example = "true")
        boolean unlocked,

        @Schema(description = "Whether the pupil has completed this task.", example = "false")
        boolean completed
) {
}
