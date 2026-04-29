package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game;

/**
 * Response DTO for the persisted progress of one task.
 *
 * @param taskNumber one-based task number within the stop point
 * @param unlocked whether the pupil may attempt this task
 * @param completed whether the pupil has completed this task
 */
public record TaskProgressResponse(
        int taskNumber,
        boolean unlocked,
        boolean completed
) {
}
