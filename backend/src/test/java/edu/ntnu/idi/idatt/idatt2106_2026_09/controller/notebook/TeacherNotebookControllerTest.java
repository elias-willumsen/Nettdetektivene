package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.notebook;

import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.PrivateNoteResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.JwtAuthenticationFilter;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.notebook.NotebookService;

/**
 * Controller test for TeacherNotebookController.
 * Test checks that a teacher can fetch a student's private notes.
 */
@WebMvcTest(TeacherNotebookController.class)
@AutoConfigureMockMvc(addFilters = false)
public class TeacherNotebookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private NotebookService notebookService;

    /**
     * Ensures that fetching pupil's private notes for teachers should return expected JSON payload
     *
     * @throws Exception if the request fails
     */
    @Test
    @DisplayName("GET /api/teacher/notebook/{username}/private-notes should return student's private notes")
    void getStudentPrivateNotes_shouldReturnPrivateNotes() throws Exception {
        List<PrivateNoteResponse> response = List.of(
            new PrivateNoteResponse(
                1, 
                "feidafe", 
                1, 
                "Lærer kan lese", 
                "Dette er elevens notat."
            )
        );

        when(notebookService.getPrivateNotesForTeacher("feidafe")).thenReturn(response);

        mockMvc.perform(get("/api/teacher/notebook/feidafe/private-notes"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(1))
        .andExpect(jsonPath("$[0].userId").value("feidafe"))
        .andExpect(jsonPath("$[0].stopId").value(1))
        .andExpect(jsonPath("$[0].title").value("Lærer kan lese"))
        .andExpect(jsonPath("$[0].content").value("Dette er elevens notat."));
    }

}
