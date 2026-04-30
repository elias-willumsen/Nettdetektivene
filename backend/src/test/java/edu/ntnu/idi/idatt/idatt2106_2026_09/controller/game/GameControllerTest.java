package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.game;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.GameProgressResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.StopPointProgressResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.TaskAttemptRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.TaskAttemptResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.TaskAttemptWithProgressResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.TaskProgressResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.GlobalExceptionHandler;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game.GameSessionNotFoundException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game.StopPointLockedException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game.TaskAlreadyCompletedException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game.TaskLockedException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.GameStatus;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.AuthenticatedUserResolver;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.JwtService;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.game.GameProgressService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Web-layer tests for persistent game progression endpoints.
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
    private GameProgressService gameProgressService;

    @MockitoBean
    private AuthenticatedUserResolver authenticatedUserResolver;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    private User user;
    private Authentication authentication;
    private UUID sessionId;
    private GameProgressResponse progress;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setUsername("pupil1");
        authentication = new TestingAuthenticationToken(user, null);
        sessionId = UUID.randomUUID();
        progress = sampleProgress(sessionId);

        when(authenticatedUserResolver.resolve(any(Authentication.class))).thenReturn(user);
    }

    /**
     * Ensures that the legacy startSession endpoint returns the expected JSON payload.
     * @throws Exception if any request fails
     */
    @Test
    void startSession_shouldKeepLegacyEndpointAndReturnPersistedSessionId() throws Exception {
        when(gameProgressService.getOrCreateProgress(user)).thenReturn(progress);

        mockMvc.perform(post("/game/sessions")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(content().string("\"" + sessionId + "\""));
    }

    /**
     * Ensures that the new startSession endpoint returns the expected JSON payload.
     * @throws Exception if any request fails
     */
    @Test
    void getSession_withExistingId_shouldReturnLegacySessionIdShape() throws Exception {
        when(gameProgressService.getProgressBySessionId(sessionId)).thenReturn(progress);

        mockMvc.perform(get("/game/sessions/{sessionId}", sessionId))
                .andExpect(status().isOk())
                .andExpect(content().string("\"" + sessionId + "\""));
    }

    /**
     * Ensures that the new startSession endpoint returns 404 when the session does not exist.
     * @throws Exception if any request fails
     */
    @Test
    void getSession_withUnknownId_shouldReturn404() throws Exception {
        UUID unknownId = UUID.randomUUID();
        when(gameProgressService.getProgressBySessionId(unknownId))
                .thenThrow(new GameSessionNotFoundException(unknownId.toString()));

        mockMvc.perform(get("/game/sessions/{sessionId}", unknownId))
                .andExpect(status().isNotFound());
    }

    /**
     * Ensures that the legacy submitTask endpoint returns the expected JSON payload.
     * @throws Exception if any request fails
     */
    @Test
    void submitTask_legacyEndpoint_shouldReturnTopLevelTaskAttemptResponse() throws Exception {
        TaskAttemptRequest request = new TaskAttemptRequest(0, 1, true, null);
        TaskAttemptResponse response = new TaskAttemptResponse(
                true,
                "Riktig svar! Fortsett til neste oppgave.",
                null,
                false,
                true,
                false,
                false
        );
        when(gameProgressService.attemptTaskLegacy(eq(user), any(TaskAttemptRequest.class))).thenReturn(response);

        mockMvc.perform(post("/game/sessions/{sessionId}/tasks", sessionId)
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Riktig svar! Fortsett til neste oppgave."))
                .andExpect(jsonPath("$.nextTaskUnlocked").value(true))
                .andExpect(jsonPath("$.progress").doesNotExist());
    }

    /**
     * Ensures that the legacy submitTask endpoint returns the expected JSON payload when the task is incorrect.
     * @throws Exception if any request fails
     */
    @Test
    void submitTask_legacyEndpoint_withIncorrectAnswer_shouldReturnRetryFeedback() throws Exception {
        TaskAttemptRequest request = new TaskAttemptRequest(0, 1, false, "CLICKED_SUSPICIOUS_LINK");
        TaskAttemptResponse response = new TaskAttemptResponse(
                false,
                "Ikke riktig - prøv igjen!",
                "Du klikket på en mistenkelig lenke.",
                true,
                false,
                false,
                false
        );
        when(gameProgressService.attemptTaskLegacy(eq(user), any(TaskAttemptRequest.class))).thenReturn(response);

        mockMvc.perform(post("/game/sessions/{sessionId}/tasks", sessionId)
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.canRetry").value(true))
                .andExpect(jsonPath("$.nextTaskUnlocked").value(false))
                .andExpect(jsonPath("$.explanation").value("Du klikket på en mistenkelig lenke."));
    }

    /**
     * Ensures that the legacy submitTask endpoint returns 404 when the session does not exist.
     * @throws Exception if any request fails
     */
    @Test
    void submitTask_legacyEndpoint_whenStopPointLocked_shouldReturn409() throws Exception {
        TaskAttemptRequest request = new TaskAttemptRequest(1, 1, true, null);
        when(gameProgressService.attemptTaskLegacy(eq(user), any(TaskAttemptRequest.class)))
                .thenThrow(new StopPointLockedException(1));

        mockMvc.perform(post("/game/sessions/{sessionId}/tasks", sessionId)
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    /**
     * Ensures that the legacy submitTask endpoint returns 404 when the session does not exist.
     * @throws Exception if any request fails
     */
    @Test
    void submitTask_legacyEndpoint_whenTaskLocked_shouldReturn409() throws Exception {
        TaskAttemptRequest request = new TaskAttemptRequest(0, 2, true, null);
        when(gameProgressService.attemptTaskLegacy(eq(user), any(TaskAttemptRequest.class)))
                .thenThrow(new TaskLockedException(2));

        mockMvc.perform(post("/game/sessions/{sessionId}/tasks", sessionId)
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    /**
     * Ensures that the legacy submitTask endpoint returns 404 when the session does not exist.
     * @throws Exception if any request fails
     */
    @Test
    void submitTask_legacyEndpoint_whenTaskAlreadyCompleted_shouldReturn409() throws Exception {
        TaskAttemptRequest request = new TaskAttemptRequest(0, 1, true, null);
        when(gameProgressService.attemptTaskLegacy(eq(user), any(TaskAttemptRequest.class)))
                .thenThrow(new TaskAlreadyCompletedException(1));

        mockMvc.perform(post("/game/sessions/{sessionId}/tasks", sessionId)
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    /**
     * Ensures that the legacy submitTask endpoint returns 400 when the stopPointIndex is out of range.
     * @throws Exception if any request fails
     */
    @Test
    void submitTask_legacyEndpoint_withOutOfRangeIndex_shouldReturn400() throws Exception {
        TaskAttemptRequest request = new TaskAttemptRequest(99, 1, true, null);
        when(gameProgressService.attemptTaskLegacy(eq(user), any(TaskAttemptRequest.class)))
                .thenThrow(new IllegalArgumentException("stopPointIndex 99 is out of range"));

        mockMvc.perform(post("/game/sessions/{sessionId}/tasks", sessionId)
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    /**
     * Ensures that the legacy submitTask endpoint returns 400 when the payload is invalid.
     * @throws Exception if any request fails
     */
    @Test
    void submitTask_legacyEndpoint_withInvalidPayload_shouldReturn400() throws Exception {
        String invalidPayload = """
                {
                  "stopPointIndex": -1,
                  "taskNumber": 1,
                  "correct": true
                }
                """;

        mockMvc.perform(post("/game/sessions/{sessionId}/tasks", sessionId)
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest());
    }

    /**
     * Ensures that the new getCurrentSession endpoint returns the expected JSON payload.
     * @throws Exception if any request fails
     */
    @Test
    void getCurrentSession_newEndpoint_shouldReturnFullProgress() throws Exception {
        when(gameProgressService.getOrCreateProgress(user)).thenReturn(progress);

        mockMvc.perform(get("/game/session")
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").value(sessionId.toString()))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.stopPoints[0].name").value("Nyhetskvartalet"))
                .andExpect(jsonPath("$.stopPoints[0].tasks[0].taskNumber").value(1));
    }

    /**
     * Ensures that the new submitTask endpoint returns the expected JSON payload.
     * @throws Exception if any request fails
     */
    @Test
    void submitTask_newEndpoint_shouldReturnAttemptAndUpdatedProgress() throws Exception {
        TaskAttemptRequest request = new TaskAttemptRequest(0, 1, true, null);
        TaskAttemptResponse attempt = new TaskAttemptResponse(
                true,
                "Riktig svar! Fortsett til neste oppgave.",
                null,
                false,
                true,
                false,
                false
        );
        when(gameProgressService.attemptTask(eq(user), any(TaskAttemptRequest.class)))
                .thenReturn(new TaskAttemptWithProgressResponse(attempt, progress));

        mockMvc.perform(post("/game/session/tasks")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attempt.success").value(true))
                .andExpect(jsonPath("$.progress.sessionId").value(sessionId.toString()));
    }

    /**
     * Creates a sample progress response for testing.
     * @param sessionId the session id
     * @return the sample progress response
     */
    private GameProgressResponse sampleProgress(UUID sessionId) {
        return new GameProgressResponse(
                sessionId,
                GameStatus.IN_PROGRESS,
                List.of(
                        new StopPointProgressResponse(
                                0,
                                1,
                                "Nyhetskvartalet",
                                true,
                                false,
                                List.of(
                                        new TaskProgressResponse(1, true, false),
                                        new TaskProgressResponse(2, false, false),
                                        new TaskProgressResponse(3, false, false)
                                )
                        )
                )
        );
    }
}
