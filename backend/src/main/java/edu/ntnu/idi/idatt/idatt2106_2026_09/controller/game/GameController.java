package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.common.ApiErrorResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.GameProgressResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.TaskAttemptRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.TaskAttemptResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.TaskAttemptWithProgressResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.AuthenticatedUserResolver;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.game.GameProgressService;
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
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller exposing persistent game progression endpoints.
 *
 * <p>The current frontend already uses the legacy session-ID endpoints. Those
 * endpoints are therefore kept, but their implementation now delegates to
 * {@link GameProgressService}, which stores progression in the database for the
 * authenticated user instead of using the old in-memory session store.</p>
 */
@Tag(name = "Game", description = "Endpoints for persistent game sessions and task progression")
@RestController
@RequestMapping("/game")
@RequiredArgsConstructor
public class GameController {

    private final GameProgressService gameProgressService;
    private final AuthenticatedUserResolver authenticatedUserResolver;

    /**
     * Legacy-compatible endpoint used by the current frontend to start or resume a session.
     *
     * <p>Despite the old name, this no longer creates a new in-memory session every time.
     * It returns the authenticated user's persisted session ID, creating the session only
     * if the user does not already have one.</p>
     *
     * @param authentication current authenticated user
     * @return 201 Created with the persisted session UUID
     */
    @Operation(
            summary = "Start or resume the current user's game session",
            description = "Returns the authenticated user's persisted game session ID. "
                    + "If the user has no session yet, one is created automatically."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Session available"),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content)
    })
    @PostMapping("/sessions")
    public ResponseEntity<UUID> startSession(Authentication authentication) {
        User user = authenticatedUserResolver.resolve(authentication);
        GameProgressResponse progress = gameProgressService.getOrCreateProgress(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(progress.sessionId());
    }

    /**
     * Legacy-compatible endpoint for looking up a persisted session ID.
     *
     * @param sessionId UUID of the session to look up
     * @return 200 OK with the session UUID, or 404 if no persisted session exists
     */
    @Operation(
            summary = "Get an existing persisted session",
            description = "Returns the UUID of the requested persisted session."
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
        GameProgressResponse progress = gameProgressService.getProgressBySessionId(sessionId);
        return ResponseEntity.ok(progress.sessionId());
    }

    /**
     * Legacy-compatible endpoint used by the current frontend to submit task attempts.
     *
     * <p>The path variable is kept so existing frontend code does not break. The actual
     * session is resolved from the authenticated user, so stale session IDs in
     * sessionStorage do not prevent the pupil from continuing.</p>
     *
     * @param sessionId legacy session ID path variable
     * @param authentication current authenticated user
     * @param request task attempt payload
     * @return 200 OK with the original task feedback response shape
     */
    @Operation(
            summary = "Submit a task answer",
            description = "Submits a pupil's answer and persists progression. This endpoint "
                    + "keeps the legacy response shape used by the current frontend."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Attempt processed: check 'success' field"),
            @ApiResponse(responseCode = "400", description = "Invalid request payload or out-of-range indices",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Stop point locked, task locked, or task already completed",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content)
    })
    @PostMapping("/sessions/{sessionId}/tasks")
    public ResponseEntity<TaskAttemptResponse> submitTask(
            @Parameter(description = "Legacy session UUID kept for frontend compatibility", required = true)
            @PathVariable UUID sessionId,
            Authentication authentication,
            @Valid @RequestBody TaskAttemptRequest request
    ) {
        User user = authenticatedUserResolver.resolve(authentication);
        TaskAttemptResponse response = gameProgressService.attemptTaskLegacy(user, request);
        return ResponseEntity.ok(response);
    }

    /**
     * New endpoint for frontend code that wants the complete persisted progress state.
     *
     * @param authentication current authenticated user
     * @return persisted progress for the authenticated user
     */
    @Operation(
            summary = "Get the current user's game progress",
            description = "Returns the authenticated user's saved game session. If the user has no session yet, one is created automatically."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Progress returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content)
    })
    @GetMapping("/session")
    public ResponseEntity<GameProgressResponse> getCurrentSession(Authentication authentication) {
        User user = authenticatedUserResolver.resolve(authentication);
    
        System.out.println("GAME SESSION USER: " + user.getUsername());
    
        GameProgressResponse response = gameProgressService.getOrCreateProgress(user);
    
        System.out.println("GAME SESSION OK: " + response.sessionId());
    
        return ResponseEntity.ok(response);
    }

    /**
     * New endpoint for submitting a task and receiving updated progress in the same response.
     *
     * @param authentication current authenticated user
     * @param request task attempt payload
     * @return task feedback and updated persisted progress
     */
    @Operation(
            summary = "Submit a task answer and return updated progress",
            description = "Submits an answer, persists progression and returns both feedback and the updated game progress."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Attempt processed: check attempt.success"),
            @ApiResponse(responseCode = "400", description = "Invalid request payload or out-of-range indices",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Stop point locked, task locked, or task already completed",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content)
    })
    @PostMapping("/session/tasks")
    public ResponseEntity<TaskAttemptWithProgressResponse> submitTaskWithProgress(
            Authentication authentication,
            @Valid @RequestBody TaskAttemptRequest request
    ) {
        User user = authenticatedUserResolver.resolve(authentication);
        return ResponseEntity.ok(gameProgressService.attemptTask(user, request));
    }
}
