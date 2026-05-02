package edu.ntnu.idi.idatt.idatt2106_2026_09.service.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.GameProgressResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.StopPointProgressResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.TaskAttemptRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.TaskAttemptResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.TaskAttemptWithProgressResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.TaskProgressResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game.GameSessionNotFoundException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.GameSession;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.StopPointProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.TaskProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game.GameSessionRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

/**
 * Coordinates persistent game progression for authenticated pupils.
 *
 * <p>This service is the bridge between the existing {@link GameEngine} and the
 * database. The engine still owns the progression rules, while this service
 * owns loading the correct user session, creating it when needed, saving the
 * result, and mapping entities to DTOs for the frontend.</p>
 */
@Service
@RequiredArgsConstructor
public class GameProgressService {

    private static final int SCORE_PER_COMPLETED_LEVEL = 115;

    private final GameSessionRepository gameSessionRepository;
    private final GameEngine gameEngine;
    private final JdbcTemplate jdbcTemplate;

    /**
     * Returns the user's existing session, or creates and starts one if none exists.
     *
     * @param user authenticated user
     * @return persisted progress for the user
     */
    @Transactional
    public GameProgressResponse getOrCreateProgress(User user) {
        return toProgressResponse(getOrCreateSession(user));
    }

    /**
     * Processes a task attempt for the authenticated user and persists the result.
     *
     * @param user authenticated user
     * @param request task attempt payload
     * @return task feedback plus updated progress
     */
    @Transactional
    public TaskAttemptWithProgressResponse attemptTask(User user, TaskAttemptRequest request) {
        GameSession session = getOrCreateSession(user);
        TaskAttemptResponse attempt = gameEngine.attemptTask(session, request);

        GameSession savedSession = gameSessionRepository.saveAndFlush(session);

        if (attempt.success()) {
            syncUserScore(user);
        }

        return new TaskAttemptWithProgressResponse(attempt, toProgressResponse(savedSession));
    }

    /**
     * Processes a task attempt and returns the legacy response shape used by the current frontend.
     *
     * @param user authenticated user
     * @param request task attempt payload
     * @return task feedback in the old top-level response format
     */
    @Transactional
    public TaskAttemptResponse attemptTaskLegacy(User user, TaskAttemptRequest request) {
        return attemptTask(user, request).attempt();
    }

    /**
     * Finds an existing persisted session by ID.
     *
     * @param sessionId session ID
     * @return persisted progress for the session
     */
    @Transactional
    public GameProgressResponse getProgressBySessionId(UUID sessionId) {
        GameSession session = gameSessionRepository.findById(sessionId)
                .orElseThrow(() -> new GameSessionNotFoundException(sessionId.toString()));
        return toProgressResponse(session);
    }

    /**
     * Finds the user's session or creates a new one in the database.
     */
    private GameSession getOrCreateSession(User user) {

        var existing = gameSessionRepository.findByUserUsername(user.getUsername());

        if (existing.isPresent()) {
            GameSession session = existing.get();

            if (ensureTeacherAccess(user, session)) {
                return gameSessionRepository.save(session);
            }

            return session;
        }

        return createSession(user);
    }

    /**
     * Creates, starts and persists a new session for the user.
     */
    private GameSession createSession(User user) {

        GameSession session = new GameSession(user);

        gameEngine.startGame(session);

        ensureTeacherAccess(user, session);

        GameSession saved = gameSessionRepository.save(session);

        return saved;
    }

    /**
     * Keeps users.score aligned with completed tasks in the user's persisted game session.
     */
    private void syncUserScore(User user) {
        Integer completedLevelCount = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM game_session
                JOIN stop_point_progress
                    ON stop_point_progress.game_session_id = game_session.game_session_id
                JOIN task_progress
                    ON task_progress.stop_point_progress_id = stop_point_progress.stop_point_progress_id
                WHERE game_session.username = ?
                  AND task_progress.completed = TRUE
                """,
                Integer.class,
                user.getUsername()
        );

        int score = (completedLevelCount == null ? 0 : completedLevelCount) * SCORE_PER_COMPLETED_LEVEL;
        jdbcTemplate.update("""
                UPDATE users
                SET score = ?
                WHERE username = ?
                """,
                score,
                user.getUsername()
        );
    }

    /**
     * Teachers should be able to enter every stop point without following normal pupil progression.
     *
     * @return true if session state was changed
     */
    private boolean ensureTeacherAccess(User user, GameSession session) {
        if (user.getRole() != SystemRole.TEACHER) {
            return false;
        }

        boolean changed = false;

        for (StopPointProgress stopPoint : session.getStopPoints()) {
            if (!stopPoint.isUnlocked()) {
                stopPoint.unlock();
                changed = true;
            }

            for (TaskProgress task : stopPoint.getTasks()) {
                if (!task.isUnlocked()) {
                    task.unlock();
                    changed = true;
                }
            }
        }

        return changed;
    }

    /**
     * Maps a session entity to a stable DTO for frontend use.
     */
    private GameProgressResponse toProgressResponse(GameSession session) {
        List<StopPointProgress> stopPoints = session.getStopPoints().stream()
                .sorted(Comparator.comparingInt(StopPointProgress::getSequenceNumber))
                .toList();

        List<StopPointProgressResponse> stopPointResponses = IntStream.range(0, stopPoints.size())
                .mapToObj(index -> toStopPointResponse(index, stopPoints.get(index)))
                .toList();

        return new GameProgressResponse(
                session.getId(),
                session.getStatus(),
                stopPointResponses
        );
    }

    /**
     * Maps a stop point entity to a DTO.
     */
    private StopPointProgressResponse toStopPointResponse(int index, StopPointProgress stopPoint) {
        List<TaskProgressResponse> taskResponses = stopPoint.getTasks().stream()
                .sorted(Comparator.comparingInt(TaskProgress::getTaskNumber))
                .map(task -> new TaskProgressResponse(
                        task.getTaskNumber(),
                        task.isUnlocked(),
                        task.isCompleted()
                ))
                .toList();

        return new StopPointProgressResponse(
                index,
                stopPoint.getSequenceNumber(),
                stopPoint.getName(),
                stopPoint.isUnlocked(),
                stopPoint.isCompleted(),
                taskResponses
        );
    }
}
