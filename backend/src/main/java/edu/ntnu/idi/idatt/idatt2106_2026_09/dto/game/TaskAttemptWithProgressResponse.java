package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Response DTO used by the new progress-aware endpoint.
 *
 * @param attempt feedback for the submitted answer
 * @param progress updated persisted game progress after the attempt
 */
@Schema(description = "Response payload after successful task attempt progression.")
public record TaskAttemptWithProgressResponse(

        @Schema(description = "Feedback for the submitted answer.")
        TaskAttemptResponse attempt,

        @Schema(description = "Updated persisted game progress.")
        GameProgressResponse progress
) {
}
