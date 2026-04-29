package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game;

/**
 * Response DTO used by the new progress-aware endpoint.
 *
 * @param attempt feedback for the submitted answer
 * @param progress updated persisted game progress after the attempt
 */
public record TaskAttemptWithProgressResponse(
        TaskAttemptResponse attempt,
        GameProgressResponse progress
) {
}
