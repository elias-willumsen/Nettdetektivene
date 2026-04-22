package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.notebook;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.JwtAuthenticationFilter;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.JwtService;

import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.OfficialNoteResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.PrivateNoteResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.UpdatePrivateNoteRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.notebook.NotebookService;

/**
 * Controller test for NotebookController.
 * This test focuses on:
 * - endpoint mappings
 * - HTTP status codes
 * - JSON response content
 * - request body handling
 * The service is mocked.
 */
@WebMvcTest(NotebookController.class)
@AutoConfigureMockMvc(addFilters = false)
class NotebookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotebookService notebookService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Ensures that fetching official notes endpoint returns the expected JSON payload
     *
     * @throws Exception if the request fails
     */
    @Test
    @DisplayName("GET /api/notebook/{studentId}/official-notes should return official notes")
    void getOfficialNotes_shouldReturnOfficialNotes() throws Exception {
        List<OfficialNoteResponse> response = List.of(
            new OfficialNoteResponse(
                1, 
                6,
                1, 
                "Nyhetskvartalet", 
                "Clickbait", 
                "Sjekk overskrifter nøye."
            )
        );

        when(notebookService.getUnlockedOfficialNotesForStudent("feidafe")).thenReturn(response);

        mockMvc.perform(get("/api/notebook/feidafe/official-notes"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(1))
        .andExpect(jsonPath("$[0].levelId").value(6))
        .andExpect(jsonPath("$[0].stopId").value(1))
        .andExpect(jsonPath("$[0].stopTitle").value("Nyhetskvartalet"))
        .andExpect(jsonPath("$[0].title").value("Clickbait"))
        .andExpect(jsonPath("$[0].content").value("Sjekk overskrifter nøye."));
    }

    /**
     * Ensures that fetching private notes endpoint should return the expected JSON payload
     *
     * @throws Exception if the request fails
     */
    @Test
    @DisplayName("GET /api/notebook/{username}/private-notes should return private notes")
    void getPrivateNotes_shouldReturnPrivateNotes() throws Exception {
        List<PrivateNoteResponse> response = List.of(
            new PrivateNoteResponse(
                1,
                "feidafe",
                1,
                "Mine tanker",
                "Jeg lærte å være mer kritisk."
            )
        );

        when(notebookService.getPrivateNotesForStudent("feidafe")).thenReturn(response);

        mockMvc.perform(get("/api/notebook/feidafe/private-notes"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(1))
        .andExpect(jsonPath("$[0].userId").value("feidafe"))
        .andExpect(jsonPath("$[0].stopId").value(1))
        .andExpect(jsonPath("$[0].title").value("Mine tanker"))
        .andExpect(jsonPath("$[0].content").value("Jeg lærte å være mer kritisk."));
    }

    /**
     * Ensures that fetching private notes per stopping point should return expected JSON payload
     *
     * @throws Exception if the request fails
     */
    @Test
    @DisplayName("GET /api/notebook/{username}/private-notes/{stopId} should return one private note")
    void getPrivateNoteForStop_shouldReturnOnePrivateNote() throws Exception {
        PrivateNoteResponse response = new PrivateNoteResponse(
            1,
            "feidafe",
            1,
            "Refleksjon",
            "Dette er notatet mitt."
        );

        when(notebookService.getPrivateNoteForStop("feidafe", 1)).thenReturn(response);

        mockMvc.perform(get("/api/notebook/feidafe/private-notes/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.userId").value("feidafe"))
        .andExpect(jsonPath("$.stopId").value(1))
        .andExpect(jsonPath("$.title").value("Refleksjon"))
        .andExpect(jsonPath("$.content").value("Dette er notatet mitt."));
    }

    /**
     * Ensures that saving or updating private notes should return expected payload
     *
     * @throws Exception if the request fails
     */
    @Test
    @DisplayName("POST /api/notebook/{username}/private-notes/{stopId} should save or update a private note")
    void saveOrUpdatePrivateNote_shouldReturnSavedNote() throws Exception {
        UpdatePrivateNoteRequest request = new UpdatePrivateNoteRequest(
            "Mine tanker",
            "jeg lærte noe nytt."
        );

        PrivateNoteResponse response = new PrivateNoteResponse(
            1,
            "feidafe",
            1,
            "Mine tanker",
            "Jeg lærte noe nytt."
        );

        when(notebookService.saveOrUpdatePrivateNote("feidafe", 1, request)).thenReturn(response);

        mockMvc.perform(put("/api/notebook/feidafe/private-notes/1")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.userId").value("feidafe"))
        .andExpect(jsonPath("$.stopId").value(1))
        .andExpect(jsonPath("$.title").value("Mine tanker"))
        .andExpect(jsonPath("$.content").value("Jeg lærte noe nytt."));

    }
}
