package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.game;


import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.stopPoint.StopPointRequestStripped;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.stopPoint.StopPointResponseStripped;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.AuthenticatedUserResolver;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.game.StopPointService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing endpoints to give all available stops, and if they are locked or unlocked.
 * Keep in mind, that available stops refer to it being listed on a user, not if the user has it unlocked.
 */
@Tag(name = "Stop", description = "Endpoints for validating stops")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/stop")
@RequiredArgsConstructor
public class StopPointController {
  private final StopPointService stopPointService;
  private final AuthenticatedUserResolver authenticatedUserResolver;

  /**
   * Available stops
   * Creates out of the completed stops, in order to know which ones are available.
   */
  @Operation(
          summary = "List available stops",
          description = "Returns stop points for the authenticated user."
  )
  @ApiResponses({
          @ApiResponse(responseCode = "200", description = "Stops returned"),
          @ApiResponse(responseCode = "400", description = "Invalid request payload", content = @Content),
          @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content)
  })
  @PostMapping("/available")
  public ResponseEntity<List<StopPointResponseStripped>> availableStops(
          Authentication authentication,
          @Valid @RequestBody StopPointRequestStripped stopPointRequest
  ) {
    User user = authenticatedUserResolver.resolve(authentication);
    return ResponseEntity.ok(stopPointService.getPathStops(user.getUsername()));
  }
}
