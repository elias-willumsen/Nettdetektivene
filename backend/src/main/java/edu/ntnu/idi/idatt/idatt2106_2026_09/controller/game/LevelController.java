package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.game;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.*;

import java.io.InputStream;


@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost", "http://127.0.0.1"})
public class LevelController {

    private final JsonNode fullGameData;
    private final ObjectMapper mapper = new ObjectMapper();

    public LevelController() throws Exception {
        InputStream is = new ClassPathResource("stoppointTasks.json").getInputStream();
        this.fullGameData = mapper.readTree(is);
    }

    @GetMapping("/locations/{locationId}/level/{levelNumber}")
    public JsonNode getLevelTask(@PathVariable int locationId, @PathVariable int levelNumber) {
        for (JsonNode stop : fullGameData.get("stopPoints")) {
            if (stop.get("stopId").asInt() == locationId) {
                for (JsonNode level : stop.get("levels")) {
                    if (level.get("level").asInt() == levelNumber) {
                        return level;
                    }
                }
            }
        }
        return null;
    }
    @GetMapping("/locations/{locationId}/intro")
    public JsonNode getStopPointIntro(@PathVariable int locationId) {
        for (JsonNode stop : fullGameData.get("stopPoints")) {
            if (stop.get("stopId").asInt() == locationId) {
                ObjectMapper mapper = new ObjectMapper();
                com.fasterxml.jackson.databind.node.ObjectNode intro = mapper.createObjectNode();
                intro.put("title", stop.get("name").asText());
                intro.put("text", stop.get("description").asText());
                return intro;
            }
        }
        return null;
    }
}