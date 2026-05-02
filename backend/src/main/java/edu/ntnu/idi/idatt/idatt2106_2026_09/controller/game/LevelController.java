package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.game;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.InputStream;

/**
 * REST controller that serves static game-level content from the bundled
 * {@code stoppointTasks.json} resource file.
 *
 * <p>The JSON file is loaded once at startup and held in memory for the
 * lifetime of the application. No database interaction is required because
 * task content is authored at build time and does not change at runtime.</p>
 *
 * <p>Base path: {@code /api}</p>
 */
@Tag(name = "Levels", description = "Endpoints for retrieving static game-level content")
@RestController
public class LevelController {

    private final JsonNode fullGameData;
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Loads and parses {@code stoppointTasks.json} from the classpath.
     *
     * @throws IllegalStateException if the resource cannot be found or parsed,
     *                               which would indicate a packaging error
     */
    public LevelController() {
        try {
            InputStream is = new ClassPathResource("stoppointTasks.json").getInputStream();
            this.fullGameData = mapper.readTree(is);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load stoppointTasks.json from classpath", e);
        }
    }

    /**
     * Returns the task data for a specific level within a stop point.
     *
     * <p>Both {@code locationId} and {@code levelNumber} are matched against the
     * {@code stopId} and {@code level} fields in the JSON, respectively.</p>
     *
     * @param locationId   zero-based ID of the stop point (e.g. 0 = Nyhetskvartalet)
     * @param levelNumber  one-based level number within the stop point (1-3)
     * @return 200 OK with the level's task node, or 404 if the combination does not exist
     */
    @Operation(
            summary = "Get task data for a level",
            description = "Returns the full task JSON node for the given stop point and level number. "
                    + "The task type field (e.g. ARTICLE_CHOICE, EMAIL_DETECTOR, IMAGE_AUTH) "
                    + "tells the frontend which component to render."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Level data returned"),
            @ApiResponse(responseCode = "404", description = "Stop point or level not found", content = @Content)
    })
    @GetMapping("/locations/{locationId}/level/{levelNumber}")
    public ResponseEntity<JsonNode> getLevelTask(
            @Parameter(description = "Zero-based stop point ID", required = true)
            @PathVariable int locationId,
            @Parameter(description = "One-based level number (1-3)", required = true)
            @PathVariable int levelNumber
    ) {
        for (JsonNode stop : fullGameData.get("stopPoints")) {
            if (stop.get("stopId").asInt() == locationId) {
                for (JsonNode level : stop.get("levels")) {
                    if (level.get("level").asInt() == levelNumber) {
                        return ResponseEntity.ok(level);
                    }
                }
            }
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * Returns the introduction text for a stop point.
     *
     * <p>The introduction is shown to the student before they begin the first task
     * at that stop point. It contains a {@code title} and a {@code text} field.</p>
     *
     * @param locationId zero-based ID of the stop point
     * @return 200 OK with an object containing {@code title} and {@code text},
     *         or 404 if no stop point with that ID exists
     */
    @Operation(
            summary = "Get introduction for a stop point",
            description = "Returns the title and introductory text shown to the student before "
                    + "they start tasks at the given stop point."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Introduction data returned"),
            @ApiResponse(responseCode = "404", description = "Stop point not found", content = @Content)
    })
    @GetMapping("/locations/{locationId}/intro")
    public ResponseEntity<JsonNode> getStopPointIntro(
            @Parameter(description = "Zero-based stop point ID", required = true)
            @PathVariable int locationId
    ) {
        for (JsonNode stop : fullGameData.get("stopPoints")) {
            if (stop.get("stopId").asInt() == locationId) {
                ObjectNode intro = mapper.createObjectNode();
                intro.put("title", stop.get("title").asText());
                intro.put("text", stop.get("text").asText());
                
                if (stop.has("img")) {
                    intro.put("img", stop.get("img").asText());
                }
                return ResponseEntity.ok(intro);
            }
        }
        return ResponseEntity.notFound().build();
    }
}
