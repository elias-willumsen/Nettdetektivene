package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.leaderboard;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.leaderboard.LeaderboardListResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.leaderboard.LeaderboardRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.leaderboard.LeaderboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

/**
 *  Enpoint for fetching classroom scores for Leaderboard
 * 
 */
@Tag(name = "Leaderboard", description = "Endpoints for leaderboard")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/leaderboard")
@RequiredArgsConstructor
public class LeaderboardController {
    
    private final LeaderboardService leaderboardService;


    @Operation(
        summary = "Get classroom avarage scores",
        description = "Returns a list of all registerd classrooms and their total average scores, and which classroom the user is registed to" 
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Scores returned"),
        @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content)
    })
    @GetMapping("/score")
    public ResponseEntity<LeaderboardListResponse> getScores (@RequestParam LeaderboardRequest request) {
        
        return ResponseEntity.ok(new LeaderboardListResponse(leaderboardService.getScores(),
         leaderboardService.findClassroom(request.username())));
    }


}
