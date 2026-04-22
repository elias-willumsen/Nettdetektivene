package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.game;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
public class TaskController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @GetMapping("/tasks/newsQuarter")
    public JsonNode getNewsQuarterTask() throws Exception {
        String sql = "SELECT json_data FROM tasks WHERE id = 'newsQuarter'";
        String jsonResult = jdbcTemplate.queryForObject(sql, String.class);

        return objectMapper.readTree(jsonResult);
    }
}