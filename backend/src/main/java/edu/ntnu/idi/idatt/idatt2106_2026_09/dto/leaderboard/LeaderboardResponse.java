package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.leaderboard;

import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.ValidationConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 *  Response payload for containing an average score to a spesific classroom
 * 
 *  @param classTitle Classroom title
 *  @param score Average score of a classroom
 */
@Schema(description = "Response of classroom with class score")
public record LeaderboardResponse( 
    @NotBlank(message = "Classroom title must not be blank")
    @Size(max = ValidationConstants.CLASSROOM_NAME_MAX, message = "Classroom tilte can not exceed 50 characters")
    @Schema(description = "Classroom tile", example = "Klasse 3B")
    String classTitle,

    @Schema(description = "The average score of the classroom", example = "117")
    int score
) {  
}
