package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.common.ApiErrorResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.TaskAttemptRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.TaskAttemptResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.GameSession;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.game.GameEngine;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.game.GameSessionStore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller exposing game progression endpoints for student clients.
 *
 * <p>The typical flow is:
 * <ol>
 *   <li>{@code POST /game/sessions} create and start a new session </li>
 *   <li>{@code GET  /game/sessions/{sessionId}} retrieve an existing session's ID </li>
 *   <li>{@code POST /game/sessions/{sessionId}/tasks} submit an answer and receive feedback </li>
 * </ol>
 * </p>
 */
@Tag(name = "Game", description = "Endpoints for managing game sessions and task progression")
@RestController
@RequestMapping("/game")
@RequiredArgsConstructor
public class GameController {

    private final GameEngine gameEngine;
    private final GameSessionStore sessionStore;

    /**
     * Creates a new game session for the student and starts it immediately.
     *
     * <p>Delegates to {@link GameSessionStore#createSession()} to allocate the session
     * and {@link GameEngine#startGame(GameSession)} to transition its status to
     * {@code IN_PROGRESS}. The returned UUID must be passed as a path variable in all
     * subsequent task-attempt requests.</p>
     *
     * @return 201 Created with the session UUID
     */
    @Operation(
            summary = "Start a new game session",
            description = "Creates and starts a new game session. The returned session ID must be "
                    + "included as a path variable in all subsequent task-attempt requests."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Session created and started"),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content)
    })
    @PostMapping("/sessions")
    public ResponseEntity<UUID> startSession() {
        GameSession session = sessionStore.createSession();
        gameEngine.startGame(session);
        return ResponseEntity.status(HttpStatus.CREATED).body(session.getId());
    }

    /**
     * Retrieves the UUID of an existing game session.
     *
     * @param sessionId UUID of the session to look up
     * @return 200 OK with the session UUID, or 404 if no session with that ID exists
     */
    @Operation(
            summary = "Get an existing session",
            description = "Returns the UUID of the requested session. Useful for clients that "
                    + "need to confirm a session is still active."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Session found"),
            @ApiResponse(responseCode = "404", description = "Session not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content)
    })
    @GetMapping("/sessions/{sessionId}")
    public ResponseEntity<UUID> getSession(
            @Parameter(description = "UUID of the game session", required = true)
            @PathVariable UUID sessionId
    ) {
        GameSession session = sessionStore.getSession(sessionId);
        return ResponseEntity.ok(session.getId());
    }

    /**
     * Submits a student's answer for a specific task and returns progression feedback.
     *
     * <p>On an <strong>incorrect</strong> answer the response contains:
     * <ul>
     *   <li>{@code success=false}</li>
     *   <li>A short message telling the student to try again</li>
     *   <li>A detailed explanation of why the answer was wrong</li>
     *   <li>{@code canRetry=true} : the student gets unlimited attempts</li>
     *   <li>{@code nextTaskUnlocked=false} : progression is blocked until a correct answer</li>
     * </ul>
     * </p>
     *
     * <p>On a <strong>correct</strong> answer the response contains:
     * <ul>
     *   <li>{@code success=true}</li>
     *   <li>A positive confirmation message</li>
     *   <li>{@code nextTaskUnlocked=true} when a subsequent task was unlocked</li>
     *   <li>{@code stopPointCompleted=true} when all tasks in the stop point are done</li>
     *   <li>{@code gameCompleted=true} when the last stop point is finished</li>
     * </ul>
     * </p>
     *
     * <p>Always returns HTTP 200, because an incorrect answer is a valid game event
     * not an HTTP error. Clients must inspect the {@code success} field to determine
     * whether the answer was correct.</p>
     *
     * @param sessionId UUID of the active game session
     * @param request   the task attempt payload (stop point index, task number,
     *                  correctness flag, optional feedback key)
     * @return 200 OK with a {@link TaskAttemptResponse}
     */
    @Operation(
            summary = "Submit a task answer",
            description = "Submits a student's answer for a task. Returns feedback including "
                    + "whether the answer was correct, a Norwegian explanation if wrong, "
                    + "and progression state flags. Always returns HTTP 200: use the "
                    + "'success' field in the body to determine correctness."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Attempt processed: check 'success' field"),
            @ApiResponse(responseCode = "400", description = "Invalid request payload or out-of-range indices",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Session not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Stop point locked, task locked, or task already completed",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content)
    })
    @PostMapping("/sessions/{sessionId}/tasks")
    public ResponseEntity<TaskAttemptResponse> submitTask(
            @Parameter(description = "UUID of the active game session", required = true)
            @PathVariable UUID sessionId,
            @Valid @RequestBody TaskAttemptRequest request
    ) {
        GameSession session = sessionStore.getSession(sessionId);
        TaskAttemptResponse response = gameEngine.attemptTask(session, request);
        return ResponseEntity.ok(response);
    }
}
