package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.GameStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

/**
 * Response DTO for the current user's persisted game progress.
 *
 * @param sessionId ID of the persisted game session
 * @param status current game status
 * @param stopPoints persisted stop point and task progress
 */
@Schema(description = "Response payload returned after successful game persistence.")
public record GameProgressResponse(

        @Schema(description = "The identifier of the game session", example = "9c858901-8a57-4791-81fe-4c455b099bc9")
        UUID sessionId,

        @Schema(description = "The current status of the game", example = "IN_PROGRESS")
        GameStatus status,

        @Schema(description = "The list of stop points and their progress")
        List<StopPointProgressResponse> stopPoints
) {
}
