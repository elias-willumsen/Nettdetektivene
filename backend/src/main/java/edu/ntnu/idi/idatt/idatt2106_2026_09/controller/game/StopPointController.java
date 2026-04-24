package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.game;


import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.stopPoint.StopPointRequestStripped;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.stopPoint.StopPointResponseStripped;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game.StopPointLockedException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing endpoints to give all available stops, and if they are locked or unlocked.
 * Keep in mind, that available stops refer to it being listed on a user, not if the user has it unlocked.
 */
@Tag(name = "Stop", description = "Endpoints for validating stops")
@RestController
@RequestMapping("/stop")
@RequiredArgsConstructor
public class StopPointController {
  /**
   * Available stops
   */
  @Operation(
          summary = "No",
          description = "Yes"
  )
  @ApiResponses({
          @ApiResponse(responseCode = "200", description = "Request granted")
  })
  @PostMapping("/available")
  public ResponseEntity<StopPointResponseStripped> AvailableStops(
          @Valid @RequestBody StopPointRequestStripped stopPointRequest
  ) throws StopPointLockedException {
    return null;
  }
}
