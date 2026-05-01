package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.leaderboard;

import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.ValidationConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 *  Request payload for finding logged in user
 *  
 *  @param username Username of logged in user
 */
@Schema(description = "Payload for finding logged in user")
public record LeaderboardRequest(

    @Schema(description = "Username that is logged in", example = "Jahn Teigen")
    @NotBlank(message = "Username can not be blank")
    @Size(max = ValidationConstants.USERNAME_MAX)
    String username

) {
}