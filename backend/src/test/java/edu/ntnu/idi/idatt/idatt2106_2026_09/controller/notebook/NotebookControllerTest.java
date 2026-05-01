package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.notebook;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.StopPointProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.TaskProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.notebook.OfficialNote;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.notebook.PrivateNote;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game.StopPointProgressRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game.TaskProgressRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.AuthenticatedUserResolver;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.JwtAuthenticationFilter;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.JwtService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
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

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private TaskProgressRepository taskProgressRepository;

    @MockitoBean
    private StopPointProgressRepository stopPointProgressRepository;

    @MockitoBean
    private AuthenticatedUserResolver authenticatedUserResolver;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Ensures that fetching official notes endpoint returns the expected JSON payload
     *
     * @throws Exception if the request fails
     */
    @Test
    @DisplayName("GET /notebook/me/official-notes should return official notes")
    void getOfficialNotes_shouldReturnOfficialNotes() throws Exception {
        User user = user("feidafe");
        OfficialNote note = officialNote();
        TaskProgress task = taskProgress();
        StopPointProgress stop = stopPointProgress();
        List<OfficialNoteResponse> response = List.of(
            new OfficialNoteResponse(
                note.getId(),
                task.getId(),
                stop.getId(),
                "Nyhetskvartalet", 
                "Clickbait", 
                "Sjekk overskrifter nøye."
            )
        );

        when(authenticatedUserResolver.resolve(any())).thenReturn(user);
        when(notebookService.getUnlockedOfficialNotesForStudent(user)).thenReturn(response);

        mockMvc.perform(get("/notebook/me/official-notes"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(note.getId().toString()))
        .andExpect(jsonPath("$[0].taskProgress").value(task.getId().toString()))
        .andExpect(jsonPath("$[0].stopPoint").value(stop.getId().toString()))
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
    @DisplayName("GET /notebook/me/private-notes should return private notes")
    void getPrivateNotes_shouldReturnPrivateNotes() throws Exception {
        User user = user("feidafe");
        PrivateNote note = privateNote();
        StopPointProgress stop = stopPointProgress();
        List<PrivateNoteResponse> response = List.of(
            new PrivateNoteResponse(
                note.getId(),
                user.getUsername(),
                stop.getId(),
                stop.getName(),
                "Mine tanker",
                "Jeg lærte å være mer kritisk."
            )
        );

        when(authenticatedUserResolver.resolve(any())).thenReturn(user);
        when(notebookService.getPrivateNotesForStudent(user)).thenReturn(response);

        mockMvc.perform(get("/notebook/me/private-notes"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(note.getId().toString()))
        .andExpect(jsonPath("$[0].username").value(user.getUsername()))
        .andExpect(jsonPath("$[0].stopPointProgressId").value(stop.getId().toString()))
        .andExpect(jsonPath("$[0].title").value("Mine tanker"))
        .andExpect(jsonPath("$[0].content").value("Jeg lærte å være mer kritisk."));
    }

    /**
     * Ensures that fetching private notes per stopping point should return expected JSON payload
     *
     * @throws Exception if the request fails
     */
    @Test
    @DisplayName("GET /notebook/me/private-notes/{stopPointProgressId} should return one private note")
    void getPrivateNoteForStop_shouldReturnPrivateNotes() throws Exception {
        User user = user("feidafe");
        PrivateNote note = privateNote();
        StopPointProgress stop = stopPointProgress();
        PrivateNoteResponse response = new PrivateNoteResponse(
            note.getId(),
            user.getUsername(),
            stop.getId(),
            stop.getName(),
            "Refleksjon",
            "Dette er notatet mitt."
        );

        when(authenticatedUserResolver.resolve(any())).thenReturn(user);
        when(stopPointProgressRepository.findById(stop.getId())).thenReturn(Optional.of(stop));
        when(notebookService.getPrivateNotesForStop(user, stop)).thenReturn(List.of(response));

        mockMvc.perform(get("/notebook/me/private-notes/" + stop.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(note.getId().toString()))
        .andExpect(jsonPath("$[0].username").value(user.getUsername()))
        .andExpect(jsonPath("$[0].stopPointProgressId").value(stop.getId().toString()))
        .andExpect(jsonPath("$[0].title").value("Refleksjon"))
        .andExpect(jsonPath("$[0].content").value("Dette er notatet mitt."));
    }

    /**
     * Ensures that saving or updating private notes should return expected payload
     *
     * @throws Exception if the request fails
     */
    @Test
    @DisplayName("POST /notebook/me/private-notes/{stopId} should save or update a private note")
    void saveOrUpdatePrivateNote_shouldReturnSavedNote() throws Exception {
        User user = user("feidafe");
        PrivateNote note = privateNote();
        StopPointProgress stop = stopPointProgress();

        UpdatePrivateNoteRequest request = new UpdatePrivateNoteRequest(
            "Mine tanker",
            "jeg lærte noe nytt."
        );

        PrivateNoteResponse response = new PrivateNoteResponse(
            note.getId(),
            user.getUsername(),
            stop.getId(),
            stop.getName(),
            "Mine tanker",
            "Jeg lærte noe nytt."
        );

        when(authenticatedUserResolver.resolve(any())).thenReturn(user);
        when(stopPointProgressRepository.findById(stop.getId())).thenReturn(Optional.of(stop));
        when(notebookService.saveOrUpdatePrivateNote(eq(user), eq(stop), any(UpdatePrivateNoteRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/notebook/me/private-notes/" + stop.getId())
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(note.getId().toString()))
        .andExpect(jsonPath("$.username").value(user.getUsername()))
        .andExpect(jsonPath("$.stopPointProgressId").value(stop.getId().toString()))
        .andExpect(jsonPath("$.title").value("Mine tanker"))
        .andExpect(jsonPath("$.content").value("Jeg lærte noe nytt."));

    }

    /**
     * Ensures that fetching pupil's private notes for teachers should return expected JSON payload
     *
     * @throws Exception if the request fails
     */
    @Test
    @DisplayName("GET /notebook/students/{username}/private-notes should return student's private notes")
    void getStudentPrivateNotes_shouldReturnPrivateNotes() throws Exception {
        User teacher = user("teacher1");
        User student = user("feidafe");
        PrivateNote note = privateNote();
        StopPointProgress stop = stopPointProgress();
        List<PrivateNoteResponse> response = List.of(
                new PrivateNoteResponse(
                        note.getId(),
                        student.getUsername(),
                        stop.getId(),
                        stop.getName(),
                        "Lærer kan lese",
                        "Dette er elevens notat."
                )
        );

        when(authenticatedUserResolver.resolve(any())).thenReturn(teacher);
        when(userRepository.findById("feidafe")).thenReturn(Optional.of(student));
        when(notebookService.getPrivateNotesForTeacher(teacher, student)).thenReturn(response);

        mockMvc.perform(get("/notebook/students/feidafe/private-notes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(note.getId().toString()))
                .andExpect(jsonPath("$[0].username").value(student.getUsername()))
                .andExpect(jsonPath("$[0].stopPointProgressId").value(stop.getId().toString()))
                .andExpect(jsonPath("$[0].title").value("Lærer kan lese"))
                .andExpect(jsonPath("$[0].content").value("Dette er elevens notat."));
    }

    /**
     * Helper method to mock a user object
     * @param username username of the user
     * @return the mocked user object
     */
    private User user(String username) {
        User user = new User();
        user.setUsername(username);
        return user;
    }

    /**
     * Helper method to mock a task progress object
     * @return the mocked task progress object
     */
    private TaskProgress taskProgress() {
        TaskProgress task = new TaskProgress();
        ReflectionTestUtils.setField(task, "id", UUID.randomUUID());
        return task;
    }

    /**
     * Helper method to create an official note fixture.
     * @return the official note fixture
     */
    private OfficialNote officialNote() {
        OfficialNote note = new OfficialNote();
        ReflectionTestUtils.setField(note, "id", UUID.randomUUID());
        return note;
    }

    /**
     * Helper method to create a private note fixture.
     * @return the private note fixture
     */
    private PrivateNote privateNote() {
        PrivateNote note = new PrivateNote();
        ReflectionTestUtils.setField(note, "id", UUID.randomUUID());
        return note;
    }

    /**
     * Helper method to create a stop point progress fixture.
     * @return the stop point progress fixture
     */
    private StopPointProgress stopPointProgress() {
        StopPointProgress stop = new StopPointProgress();
        ReflectionTestUtils.setField(stop, "id", UUID.randomUUID());
        return stop;
    }

}
