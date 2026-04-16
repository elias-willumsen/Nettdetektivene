package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Response returned after a student submits a task attempt.
 *
 * <p>Contains whether the attempt succeeded, a human-readable message
 * the frontend can display directly to the student, a detailed explanation
 * of why the answer was wrong (when applicable), and whether the next task
 * is now unlocked.</p>
 *
 * @param success         true if the task was completed successfully
 * @param message         short status message shown to the student
 * @param explanation     detailed explanation of the error shown on failure,
 *                        null on success
 * @param canRetry        true if the student is allowed to try again
 * @param nextTaskUnlocked true if the next task was unlocked by this attempt
 * @param stopPointCompleted true if all tasks in the stop point are now done
 * @param gameCompleted   true if the entire game session is now finished
 */
@Schema(description = "Result of a task attempt, including feedback for the student.")
public record TaskAttemptResponse(

        @Schema(description = "Whether the task was completed successfully.", example = "false")
        boolean success,

        @Schema(description = "Short status message shown to the student.", example = "Ikke riktig – prøv igjen!")
        String message,

        @Schema(description = "Detailed explanation of what was wrong. Null on success.", example = "Du klikket på en farlig lenke. Se nøye på avsenderadressen – Vipps sender alltid fra vipps.no.")
        String explanation,

        @Schema(description = "Whether the student may retry the same task.", example = "true")
        boolean canRetry,

        @Schema(description = "Whether the next task in this stop point was unlocked.", example = "false")
        boolean nextTaskUnlocked,

        @Schema(description = "Whether all tasks in the current stop point are completed.", example = "false")
        boolean stopPointCompleted,

        @Schema(description = "Whether the entire game session is now completed.", example = "false")
        boolean gameCompleted
) {}
