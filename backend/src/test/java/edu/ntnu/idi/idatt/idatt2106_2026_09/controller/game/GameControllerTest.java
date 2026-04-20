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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Web layer slice tests for GameController.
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

    @Test
    void startSession_shouldReturn201WithSessionId() throws Exception {
        GameSession session = new GameSession();
        when(sessionStore.createSession()).thenReturn(session);

        mockMvc.perform(post("/game/sessions")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(content().string("\"" + session.getId() + "\""));
    }

    @Test
    void startSession_shouldCallStartGameOnCreatedSession() throws Exception {
        GameSession session = new GameSession();
        when(sessionStore.createSession()).thenReturn(session);

        mockMvc.perform(post("/game/sessions")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated());

        verify(sessionStore, times(1)).createSession();
        verify(gameEngine, times(1)).startGame(session);
    }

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

    @Test
    void submitTask_withIncorrectAnswer_shouldReturn200WithSuccessFalseAndExplanation() throws Exception {
        UUID sessionId = UUID.randomUUID();
        TaskAttemptRequest request = new TaskAttemptRequest(0, 1, false, "CLICKED_SUSPICIOUS_LINK");
        TaskAttemptResponse failResponse = new TaskAttemptResponse(
                false,
                "Ikke riktig – prøv igjen!",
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
                .andExpect(jsonPath("$.message").value("Ikke riktig – prøv igjen!"))
                .andExpect(jsonPath("$.explanation").value("Du klikket på en mistenkelig lenke."));
    }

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
}