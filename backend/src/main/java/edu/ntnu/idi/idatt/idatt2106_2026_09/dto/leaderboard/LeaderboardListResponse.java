package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.leaderboard;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 *  Respons payload representing average score of all classrooms,
 *  and which classroom the logged in user is registerd.
 *  
 *  @param leaderboardResponses List of LeaderboardResponse's
 *  @param classroomTitle Title of classroom user is registerd
 */
@Schema(description = "Respons payload for calculation of scores")
public record LeaderboardListResponse(
    @Schema(description = "List of all classroms with a average score")
    List<LeaderboardResponse> leaderboardResponses,

    @Schema(description = "Title of classrom user is registerd to")
    String classroomTitle
) {
}
