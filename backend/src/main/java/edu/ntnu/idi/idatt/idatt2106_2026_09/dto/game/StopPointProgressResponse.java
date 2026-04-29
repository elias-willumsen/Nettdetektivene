package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game;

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
public record StopPointProgressResponse(
        int stopPointIndex,
        int sequenceNumber,
        String name,
        boolean unlocked,
        boolean completed,
        List<TaskProgressResponse> tasks
) {
}
