package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.GameStatus;

import java.util.List;
import java.util.UUID;

/**
 * Response DTO for the current user's persisted game progress.
 *
 * @param sessionId ID of the persisted game session
 * @param status current game status
 * @param stopPoints persisted stop point and task progress
 */
public record GameProgressResponse(
        UUID sessionId,
        GameStatus status,
        List<StopPointProgressResponse> stopPoints
) {
}
