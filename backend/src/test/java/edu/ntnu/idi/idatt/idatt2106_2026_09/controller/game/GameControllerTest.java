package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.game;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.TaskAttemptRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.TaskAttemptResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.GlobalExceptionHandler;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game.GameSessionNotFoundException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game.StopPointLockedException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game.TaskAlreadyCompletedException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game.TaskLockedException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.GameSession;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.JwtService;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.game.GameEngine;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.game.GameSessionStore;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Web-layer slice tests for {@link GameController}.
 *
 * <p>Uses {@link WebMvcTest} to load only the controller and its direct
 * dependencies. {@link GameEngine} and {@link GameSessionStore} are mocked so
 * these tests stay isolated from persistence and business logic.</p>
 *
 * <p>Security filters are disabled via {@code addFilters = false} so that
 * authentication does not interfere with the HTTP assertions.</p>
 */
@WebMvcTest(GameController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class GameControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private GameEngine gameEngine;

    @MockitoBean
    private GameSessionStore sessionStore;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    // POST /game/sessions

    /**
     * A successful POST to /game/sessions must return 201 Created together with
     * the UUID of the newly created session.
     */
    @Test
    void startSession_shouldReturn201WithSessionId() throws Exception {
        GameSession session = new GameSession();
        when(sessionStore.createSession()).thenReturn(session);

        mockMvc.perform(post("/game/sessions")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(content().string("\"" + session.getId() + "\""));
    }

    /**
     * The controller must delegate to both {@link GameSessionStore#createSession()}
     * and {@link GameEngine#startGame(GameSession)} exactly once per request.
     */
    @Test
    void startSession_shouldCreateSessionAndCallStartGame() throws Exception {
        GameSession session = new GameSession();
        when(sessionStore.createSession()).thenReturn(session);

        mockMvc.perform(post("/game/sessions")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated());

        verify(sessionStore, times(1)).createSession();
        verify(gameEngine,   times(1)).startGame(session);
    }

    // GET /game/sessions/{sessionId}

    /**
     * A GET request for an existing session must return 200 OK with the session UUID.
     */
    @Test
    void getSession_withExistingId_shouldReturn200WithSessionId() throws Exception {
        GameSession session = new GameSession();
        when(sessionStore.getSession(session.getId())).thenReturn(session);

        mockMvc.perform(get("/game/sessions/{sessionId}", session.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string("\"" + session.getId() + "\""));
    }

    /**
     * A GET request for an unknown session ID must return 404 Not Found.
     */
    @Test
    void getSession_withUnknownId_shouldReturn404() throws Exception {
        UUID unknownId = UUID.randomUUID();
        when(sessionStore.getSession(unknownId))
                .thenThrow(new GameSessionNotFoundException(unknownId.toString()));

        mockMvc.perform(get("/game/sessions/{sessionId}", unknownId))
                .andExpect(status().isNotFound());
    }

    // POST /game/sessions/{sessionId}/tasks, happy path

    /**
     * A correct answer must return 200 OK with {@code success=true} and the
     * expected progression flags.
     */
    @Test
    void submitTask_withCorrectAnswer_shouldReturn200WithSuccessTrue() throws Exception {
        UUID sessionId = UUID.randomUUID();
        TaskAttemptRequest request = new TaskAttemptRequest(0, 1, true, null);
        TaskAttemptResponse successResponse = new TaskAttemptResponse(
                true,
                "Riktig svar! Fortsett til neste oppgave.",
                null,
                false,
                true,
                false,
                false
        );

        when(sessionStore.getSession(sessionId)).thenReturn(new GameSession());
        when(gameEngine.attemptTask(any(), any())).thenReturn(successResponse);

        mockMvc.perform(post("/game/sessions/{sessionId}/tasks", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.canRetry").value(false))
                .andExpect(jsonPath("$.nextTaskUnlocked").value(true))
                .andExpect(jsonPath("$.stopPointCompleted").value(false))
                .andExpect(jsonPath("$.gameCompleted").value(false))
                .andExpect(jsonPath("$.message").value("Riktig svar! Fortsett til neste oppgave."))
                .andExpect(jsonPath("$.explanation").doesNotExist());
    }

    /**
     * An incorrect answer must return 200 OK with {@code success=false},
     * {@code canRetry=true}, and a non-null explanation.
     */
    @Test
    void submitTask_withIncorrectAnswer_shouldReturn200WithSuccessFalseAndExplanation() throws Exception {
        UUID sessionId = UUID.randomUUID();
        TaskAttemptRequest request = new TaskAttemptRequest(0, 1, false, "CLICKED_SUSPICIOUS_LINK");
        TaskAttemptResponse failResponse = new TaskAttemptResponse(
                false,
                "Ikke riktig, prøv igjen!",
                "Du klikket på en mistenkelig lenke.",
                true,
                false,
                false,
                false
        );

        when(sessionStore.getSession(sessionId)).thenReturn(new GameSession());
        when(gameEngine.attemptTask(any(), any())).thenReturn(failResponse);

        mockMvc.perform(post("/game/sessions/{sessionId}/tasks", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.canRetry").value(true))
                .andExpect(jsonPath("$.nextTaskUnlocked").value(false))
                .andExpect(jsonPath("$.stopPointCompleted").value(false))
                .andExpect(jsonPath("$.gameCompleted").value(false))
                .andExpect(jsonPath("$.message").value("Ikke riktig, prøv igjen!"))
                .andExpect(jsonPath("$.explanation").value("Du klikket på en mistenkelig lenke."));
    }

    /**
     * Completing the last task in a stop point must return {@code stopPointCompleted=true}.
     */
    @Test
    void submitTask_stopPointCompleted_shouldReturn200WithStopPointCompletedTrue() throws Exception {
        UUID sessionId = UUID.randomUUID();
        TaskAttemptRequest request = new TaskAttemptRequest(0, 3, true, null);
        TaskAttemptResponse completedResponse = new TaskAttemptResponse(
                true,
                "Bra jobba! Du har fullført Nyhetskvartalet!",
                null,
                false,
                false,
                true,
                false
        );

        when(sessionStore.getSession(sessionId)).thenReturn(new GameSession());
        when(gameEngine.attemptTask(any(), any())).thenReturn(completedResponse);

        mockMvc.perform(post("/game/sessions/{sessionId}/tasks", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stopPointCompleted").value(true))
                .andExpect(jsonPath("$.gameCompleted").value(false))
                .andExpect(jsonPath("$.message").value("Bra jobba! Du har fullført Nyhetskvartalet!"));
    }

    /**
     * Completing the last task in the last stop point must return {@code gameCompleted=true}.
     */
    @Test
    void submitTask_gameCompleted_shouldReturn200WithGameCompletedTrue() throws Exception {
        UUID sessionId = UUID.randomUUID();
        TaskAttemptRequest request = new TaskAttemptRequest(2, 3, true, null);
        TaskAttemptResponse gameEndResponse = new TaskAttemptResponse(
                true,
                "Bra jobba! Du har fullført Postkontoret!",
                null,
                false,
                false,
                true,
                true
        );

        when(sessionStore.getSession(sessionId)).thenReturn(new GameSession());
        when(gameEngine.attemptTask(any(), any())).thenReturn(gameEndResponse);

        mockMvc.perform(post("/game/sessions/{sessionId}/tasks", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gameCompleted").value(true))
                .andExpect(jsonPath("$.message").value("Bra jobba! Du har fullført Postkontoret!"));
    }

    // POST /game/sessions/{sessionId}/tasks, error cases

    /**
     * An unknown session ID in the path must return 404 Not Found.
     */
    @Test
    void submitTask_withUnknownSessionId_shouldReturn404() throws Exception {
        UUID unknownId = UUID.randomUUID();
        TaskAttemptRequest request = new TaskAttemptRequest(0, 1, true, null);

        when(sessionStore.getSession(unknownId))
                .thenThrow(new GameSessionNotFoundException(unknownId.toString()));

        mockMvc.perform(post("/game/sessions/{sessionId}/tasks", unknownId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(result ->
                        assertInstanceOf(GameSessionNotFoundException.class, result.getResolvedException()));
    }

    /**
     * Attempting a task on a locked stop point must return 409 Conflict.
     */
    @Test
    void submitTask_withLockedStopPoint_shouldReturn409() throws Exception {
        UUID sessionId = UUID.randomUUID();
        TaskAttemptRequest request = new TaskAttemptRequest(1, 1, true, null);

        when(sessionStore.getSession(sessionId)).thenReturn(new GameSession());
        when(gameEngine.attemptTask(any(), any()))
                .thenThrow(new StopPointLockedException(1));

        mockMvc.perform(post("/game/sessions/{sessionId}/tasks", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(result ->
                        assertInstanceOf(StopPointLockedException.class, result.getResolvedException()));
    }

    /**
     * Attempting a locked task within an unlocked stop point must return 409 Conflict.
     */
    @Test
    void submitTask_withLockedTask_shouldReturn409() throws Exception {
        UUID sessionId = UUID.randomUUID();
        TaskAttemptRequest request = new TaskAttemptRequest(0, 2, true, null);

        when(sessionStore.getSession(sessionId)).thenReturn(new GameSession());
        when(gameEngine.attemptTask(any(), any()))
                .thenThrow(new TaskLockedException(2));

        mockMvc.perform(post("/game/sessions/{sessionId}/tasks", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(result ->
                        assertInstanceOf(TaskLockedException.class, result.getResolvedException()));
    }

    /**
     * Re-submitting an already completed task must return 409 Conflict.
     */
    @Test
    void submitTask_withAlreadyCompletedTask_shouldReturn409() throws Exception {
        UUID sessionId = UUID.randomUUID();
        TaskAttemptRequest request = new TaskAttemptRequest(0, 1, true, null);

        when(sessionStore.getSession(sessionId)).thenReturn(new GameSession());
        when(gameEngine.attemptTask(any(), any()))
                .thenThrow(new TaskAlreadyCompletedException(1));

        mockMvc.perform(post("/game/sessions/{sessionId}/tasks", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(result ->
                        assertInstanceOf(TaskAlreadyCompletedException.class, result.getResolvedException()));
    }

    /**
     * An out-of-range {@code stopPointIndex} must return 400 Bad Request.
     */
    @Test
    void submitTask_withOutOfRangeStopPointIndex_shouldReturn400() throws Exception {
        UUID sessionId = UUID.randomUUID();
        TaskAttemptRequest request = new TaskAttemptRequest(99, 1, true, null);

        when(sessionStore.getSession(sessionId)).thenReturn(new GameSession());
        when(gameEngine.attemptTask(any(), any()))
                .thenThrow(new IllegalArgumentException("stopPointIndex 99 is out of range"));

        mockMvc.perform(post("/game/sessions/{sessionId}/tasks", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    /**
     * A {@code null} value for the {@code correct} field must fail bean validation
     * and return 400 Bad Request before the controller logic is reached.
     */
    @Test
    void submitTask_withNullCorrectField_shouldReturn400FromBeanValidation() throws Exception {
        UUID sessionId = UUID.randomUUID();
        String invalidBody = """
                {
                  "stopPointIndex": 0,
                  "taskNumber": 1,
                  "correct": null
                }
                """;

        mockMvc.perform(post("/game/sessions/{sessionId}/tasks", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest());
    }

    /**
     * A negative {@code taskNumber} must fail bean validation and return 400 Bad Request.
     */
    @Test
    void submitTask_withNegativeTaskNumber_shouldReturn400FromBeanValidation() throws Exception {
        UUID sessionId = UUID.randomUUID();
        String invalidBody = """
                {
                  "stopPointIndex": 0,
                  "taskNumber": -1,
                  "correct": true
                }
                """;

        mockMvc.perform(post("/game/sessions/{sessionId}/tasks", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest());
    }

    /**
     * A negative {@code stopPointIndex} must fail bean validation and return 400 Bad Request.
     */
    @Test
    void submitTask_withNegativeStopPointIndex_shouldReturn400FromBeanValidation() throws Exception {
        UUID sessionId = UUID.randomUUID();
        String invalidBody = """
                {
                  "stopPointIndex": -1,
                  "taskNumber": 1,
                  "correct": true
                }
                """;

        mockMvc.perform(post("/game/sessions/{sessionId}/tasks", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest());
    }
}
