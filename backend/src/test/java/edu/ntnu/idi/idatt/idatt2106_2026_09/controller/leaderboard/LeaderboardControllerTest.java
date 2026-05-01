package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.leaderboard;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.leaderboard.LeaderboardResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.JwtService;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.leaderboard.LeaderboardService;

@WebMvcTest(LeaderboardController.class)
@AutoConfigureMockMvc(addFilters = false)
public class LeaderboardControllerTest {
    
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LeaderboardService leaderboardService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    void getScores_returnsLeaderboardAndUserClassroom() throws Exception {
        List<LeaderboardResponse> scores = List.of(
            new LeaderboardResponse("Klasse 1A", 56));

        when(leaderboardService.getScores()).thenReturn(scores);
        when(leaderboardService.findClassroom(anyString())).thenReturn("Klasse 1A");


        mockMvc.perform(get("/leaderboard/score").param("request", "John")).andExpect(status().isOk())
        .andExpect(jsonPath("$.leaderboardResponses").isArray())
        .andExpect(jsonPath("$.leaderboardResponses[0].classTitle").value("Klasse 1A"))
        .andExpect(jsonPath("$.leaderboardResponses[0].score").value(56))
        .andExpect(jsonPath("$.classroomTitle").value("Klasse 1A"));
    }

}
