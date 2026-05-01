package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.notebook;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.StopPointProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.TaskProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.notebook.OfficialNote;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.notebook.PrivateNote;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game.TaskProgressRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.AuthenticatedUserResolver;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.JwtAuthenticationFilter;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.JwtService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.OfficialNoteResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.PrivateNoteResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.UpdatePrivateNoteRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.notebook.NotebookService;

/**
 * Unit tests for {@link NotebookController}, using MockMvc with security filters disabled.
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
    private AuthenticatedUserResolver authenticatedUserResolver;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Ensures the official-notes endpoint returns the mapped notes with correct JSON fields.
     */
    @Test
    @DisplayName("GET /notebook/me/official-notes should return official notes")
    void getOfficialNotes_shouldReturnOfficialNotes() throws Exception {
        User user = user("feidafe");
        OfficialNote note = officialNote();
        TaskProgress task = taskProgress();
        StopPointProgress stop = stopPointProgress();

        List<OfficialNoteResponse> response = List.of(new OfficialNoteResponse(
                note.getId(), task.getId(), stop.getId(),
                "Nyhetskvartalet", "Clickbait", "Sjekk overskrifter nøye."));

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
     * Ensures the private-notes endpoint returns all notes for the authenticated user.
     */
    @Test
    @DisplayName("GET /notebook/me/private-notes should return private notes")
    void getPrivateNotes_shouldReturnPrivateNotes() throws Exception {
        User user = user("feidafe");
        PrivateNote note = privateNote();
        StopPointProgress stop = stopPointProgress();

        List<PrivateNoteResponse> response = List.of(new PrivateNoteResponse(
                note.getId(), user.getUsername(), stop.getId(), stop.getName(),
                "Mine tanker", "Jeg lærte å være mer kritisk."));

        when(authenticatedUserResolver.resolve(any())).thenReturn(user);
        when(notebookService.getPrivateNotesForStudent(user)).thenReturn(response);

        mockMvc.perform(get("/notebook/me/private-notes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(note.getId().toString()))
                .andExpect(jsonPath("$[0].username").value(user.getUsername()))
                .andExpect(jsonPath("$[0].stopPoint").value(stop.getId().toString()))
                .andExpect(jsonPath("$[0].title").value("Mine tanker"))
                .andExpect(jsonPath("$[0].content").value("Jeg lærte å være mer kritisk."));
    }

    /**
     * Ensures the stop-scoped private-notes endpoint returns notes for the given stop.
     */
    @Test
    @DisplayName("GET /notebook/me/private-notes/{stopId} should return private notes for stop")
    void getPrivateNoteForStop_shouldReturnPrivateNotes() throws Exception {
        User user = user("feidafe");
        PrivateNote note = privateNote();
        StopPointProgress stop = stopPointProgress();

        PrivateNoteResponse response = new PrivateNoteResponse(
                note.getId(), user.getUsername(), stop.getId(), stop.getName(),
                "Refleksjon", "Dette er notatet mitt.");

        when(authenticatedUserResolver.resolve(any())).thenReturn(user);
        when(notebookService.getPrivateNotesForStop(user, stop.getId())).thenReturn(List.of(response));

        mockMvc.perform(get("/notebook/me/private-notes/" + stop.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(note.getId().toString()))
                .andExpect(jsonPath("$[0].username").value(user.getUsername()))
                .andExpect(jsonPath("$[0].stopPoint").value(stop.getId().toString()))
                .andExpect(jsonPath("$[0].title").value("Refleksjon"))
                .andExpect(jsonPath("$[0].content").value("Dette er notatet mitt."));
    }

    /**
     * Ensures the create endpoint responds with 201 and the new note body.
     */
    @Test
    @DisplayName("POST /notebook/me/private-notes/{stopId} should create a new private note")
    void createPrivateNote_shouldReturnCreatedNote() throws Exception {
        User user = user("feidafe");
        PrivateNote note = privateNote();
        StopPointProgress stop = stopPointProgress();

        UpdatePrivateNoteRequest request = new UpdatePrivateNoteRequest(null, "Nytt innhold.");
        PrivateNoteResponse response = new PrivateNoteResponse(
                note.getId(), user.getUsername(), stop.getId(), stop.getName(),
                "Refleksjon", "Nytt innhold.");

        when(authenticatedUserResolver.resolve(any())).thenReturn(user);
        when(notebookService.createPrivateNote(eq(user), eq(stop.getId()), any(UpdatePrivateNoteRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/notebook/me/private-notes/" + stop.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(note.getId().toString()))
                .andExpect(jsonPath("$.content").value("Nytt innhold."));
    }

    /**
     * Ensures the update endpoint responds with 200 and the updated note body.
     */
    @Test
    @DisplayName("PUT /notebook/me/private-notes/{noteId} should update an existing note")
    void updatePrivateNote_shouldReturnUpdatedNote() throws Exception {
        User user = user("feidafe");
        PrivateNote note = privateNote();
        StopPointProgress stop = stopPointProgress();
        UUID noteId = note.getId();

        UpdatePrivateNoteRequest request = new UpdatePrivateNoteRequest(null, "Oppdatert innhold.");
        PrivateNoteResponse response = new PrivateNoteResponse(
                noteId, user.getUsername(), stop.getId(), stop.getName(),
                "Refleksjon", "Oppdatert innhold.");

        when(authenticatedUserResolver.resolve(any())).thenReturn(user);
        when(notebookService.updatePrivateNote(eq(user), eq(noteId), any(UpdatePrivateNoteRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/notebook/me/private-notes/" + noteId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(noteId.toString()))
                .andExpect(jsonPath("$.content").value("Oppdatert innhold."));
    }

    /**
     * Ensures the delete endpoint responds with 204 No Content.
     */
    @Test
    @DisplayName("DELETE /notebook/me/private-notes/{noteId} should return 204")
    void deletePrivateNote_shouldReturn204() throws Exception {
        User user = user("feidafe");
        UUID noteId = UUID.randomUUID();

        when(authenticatedUserResolver.resolve(any())).thenReturn(user);
        doNothing().when(notebookService).deletePrivateNote(user, noteId);

        mockMvc.perform(delete("/notebook/me/private-notes/" + noteId))
                .andExpect(status().isNoContent());
    }

    /**
     * Ensures the teacher-facing endpoint returns a student's private notes.
     */
    @Test
    @DisplayName("GET /notebook/students/{username}/private-notes should return student notes")
    void getStudentPrivateNotes_shouldReturnPrivateNotes() throws Exception {
        User teacher = user("teacher1");
        User student = user("feidafe");
        PrivateNote note = privateNote();
        StopPointProgress stop = stopPointProgress();

        List<PrivateNoteResponse> response = List.of(new PrivateNoteResponse(
                note.getId(), student.getUsername(), stop.getId(), stop.getName(),
                "Lærer kan lese", "Dette er elevens notat."));

        when(authenticatedUserResolver.resolve(any())).thenReturn(teacher);
        when(userRepository.findById("feidafe")).thenReturn(Optional.of(student));
        when(notebookService.getPrivateNotesForTeacher(teacher, student)).thenReturn(response);

        mockMvc.perform(get("/notebook/students/feidafe/private-notes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(note.getId().toString()))
                .andExpect(jsonPath("$[0].username").value(student.getUsername()))
                .andExpect(jsonPath("$[0].stopPoint").value(stop.getId().toString()))
                .andExpect(jsonPath("$[0].title").value("Lærer kan lese"))
                .andExpect(jsonPath("$[0].content").value("Dette er elevens notat."));
    }

    // --- Fixtures ---

    private User user(String username) {
        User user = new User();
        user.setUsername(username);
        return user;
    }

    private TaskProgress taskProgress() {
        TaskProgress task = new TaskProgress();
        ReflectionTestUtils.setField(task, "id", UUID.randomUUID());
        return task;
    }

    private OfficialNote officialNote() {
        OfficialNote note = new OfficialNote();
        ReflectionTestUtils.setField(note, "id", UUID.randomUUID());
        return note;
    }

    private PrivateNote privateNote() {
        PrivateNote note = new PrivateNote();
        ReflectionTestUtils.setField(note, "id", UUID.randomUUID());
        return note;
    }

    private StopPointProgress stopPointProgress() {
        StopPointProgress stop = new StopPointProgress();
        ReflectionTestUtils.setField(stop, "id", UUID.randomUUID());
        return stop;
    }
}
