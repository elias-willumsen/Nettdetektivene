package edu.ntnu.idi.idatt.idatt2106_2026_09.service.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.GameProgressResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.TaskAttemptRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.TaskAttemptResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.TaskAttemptWithProgressResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game.GameSessionNotFoundException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.GameStatus;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.GameSession;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game.GameSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for persistent game progression orchestration.
 */
@ExtendWith(MockitoExtension.class)
class GameProgressServiceTest {

    @Mock
    private GameSessionRepository gameSessionRepository;

    @Mock
    private JdbcTemplate jdbcTemplate;

    private GameProgressService gameProgressService;
    private User user;

    @BeforeEach
    void setUp() {
        gameProgressService = new GameProgressService(
                gameSessionRepository,
                new GameEngine(new TaskFeedbackProvider()),
                jdbcTemplate
        );

        user = new User();
        user.setUsername("pupil1");

        when(jdbcTemplate.queryForObject(anyString(), eq(Integer.class), eq("pupil1"))).thenReturn(0);
    }

    /**
     * Ensures that the game progress service can create a new session and return it if not already existing.
     */
    @Test
    void getOrCreateProgress_withoutExistingSession_shouldCreateStartSaveAndReturnProgress() {
        when(gameSessionRepository.findByUserUsername("pupil1")).thenReturn(Optional.empty());
        when(gameSessionRepository.save(any(GameSession.class))).thenAnswer(invocation -> invocation.getArgument(0));

        GameProgressResponse response = gameProgressService.getOrCreateProgress(user);

        assertNotNull(response.sessionId());
        assertEquals(GameStatus.IN_PROGRESS, response.status());
        assertEquals(4, response.stopPoints().size());
        assertTrue(response.stopPoints().getFirst().unlocked());
        assertFalse(response.stopPoints().get(1).unlocked());
        assertEquals(3, response.stopPoints().getFirst().tasks().size());
        assertTrue(response.stopPoints().getFirst().tasks().getFirst().unlocked());
        assertFalse(response.stopPoints().getFirst().tasks().get(1).unlocked());

        verify(gameSessionRepository).save(any(GameSession.class));
    }

    /**
     * Ensures that the game progress service can return an existing session if it exists.
     */
    @Test
    void getOrCreateProgress_withExistingSession_shouldReuseSessionWithoutSavingNewOne() {
        GameSession existing = new GameSession(user);
        existing.start();
        when(gameSessionRepository.findByUserUsername("pupil1")).thenReturn(Optional.of(existing));

        GameProgressResponse response = gameProgressService.getOrCreateProgress(user);

        assertEquals(existing.getId(), response.sessionId());
        assertEquals(GameStatus.IN_PROGRESS, response.status());
        verify(gameSessionRepository, never()).save(any(GameSession.class));
    }

    /**
     * Ensures that the game progress service can mark a task as completed and unlock the next task.
     */
    @Test
    void attemptTask_withCorrectAnswer_shouldPersistCompletionAndReturnLegacyCompatibleAttempt() {
        GameSession session = new GameSession(user);
        session.start();
        when(gameSessionRepository.findByUserUsername("pupil1")).thenReturn(Optional.of(session));
        when(gameSessionRepository.saveAndFlush(any(GameSession.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TaskAttemptResponse response = gameProgressService.attemptTaskLegacy(
                user,
                new TaskAttemptRequest(0, 1, true, null)
        );

        assertTrue(response.success());
        assertFalse(response.canRetry());
        assertTrue(response.nextTaskUnlocked());
        assertTrue(session.getStopPoints().getFirst().getTasks().getFirst().isCompleted());
        assertTrue(session.getStopPoints().getFirst().getTasks().get(1).isUnlocked());
        verify(gameSessionRepository).saveAndFlush(session);
    }

    /**
     * Ensures that the game progress service can mark a task as incomplete and persist the attempt state.
     */
    @Test
    void attemptTask_withIncorrectAnswer_shouldNotUnlockNextTaskButStillPersistAttemptState() {
        GameSession session = new GameSession(user);
        session.start();
        when(gameSessionRepository.findByUserUsername("pupil1")).thenReturn(Optional.of(session));
        when(gameSessionRepository.saveAndFlush(any(GameSession.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TaskAttemptWithProgressResponse response = gameProgressService.attemptTask(
                user,
                new TaskAttemptRequest(0, 1, false, "CLICKED_SUSPICIOUS_LINK")
        );

        assertFalse(response.attempt().success());
        assertTrue(response.attempt().canRetry());
        assertFalse(response.attempt().nextTaskUnlocked());
        assertFalse(session.getStopPoints().getFirst().getTasks().getFirst().isCompleted());
        assertFalse(session.getStopPoints().getFirst().getTasks().get(1).isUnlocked());
        assertNotNull(response.progress());
        verify(gameSessionRepository).saveAndFlush(session);
    }

    /**
     * Ensures that the game progress service can unlock the next stop point and return updated progress.
     */
    @Test
    void attemptTask_whenStopPointCompleted_shouldUnlockNextStopPointAndReturnUpdatedProgress() {
        GameSession session = new GameSession(user);
        session.start();
        session.getStopPoints().getFirst().getTasks().getFirst().complete();
        session.getStopPoints().getFirst().getTasks().get(1).unlock();
        session.getStopPoints().getFirst().getTasks().get(1).complete();
        session.getStopPoints().getFirst().getTasks().get(2).unlock();

        when(gameSessionRepository.findByUserUsername("pupil1")).thenReturn(Optional.of(session));
        when(gameSessionRepository.saveAndFlush(any(GameSession.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TaskAttemptWithProgressResponse response = gameProgressService.attemptTask(
                user,
                new TaskAttemptRequest(0, 3, true, null)
        );

        assertTrue(response.attempt().success());
        assertTrue(response.attempt().stopPointCompleted());
        assertTrue(session.getStopPoints().getFirst().isCompleted());
        assertTrue(session.getStopPoints().get(1).isUnlocked());
        assertTrue(response.progress().stopPoints().get(1).unlocked());
    }

    /**
     * Ensures that the game progress service can complete the game when all tasks are completed.
     */
    @Test
    void attemptTask_whenFinalTaskCompleted_shouldCompleteGame() {
        GameSession session = new GameSession(user);
        session.start();
        completeStopPoint(session, 0);
        completeStopPoint(session, 1);
        completeStopPoint(session, 2);
        prepareFinalBossForLastTask(session);

        when(gameSessionRepository.findByUserUsername("pupil1")).thenReturn(Optional.of(session));
        when(gameSessionRepository.saveAndFlush(any(GameSession.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TaskAttemptWithProgressResponse response = gameProgressService.attemptTask(
                user,
                new TaskAttemptRequest(3, 4, true, null)
        );

        assertTrue(response.attempt().gameCompleted());
        assertEquals(GameStatus.COMPLETED, response.progress().status());
        assertEquals(GameStatus.COMPLETED, session.getStatus());
    }

    /**
     * Ensures that the game progress service can return the progress of a specific session.
     */
    @Test
    void getProgressBySessionId_withUnknownSession_shouldThrowNotFoundException() {
        UUID unknownId = UUID.randomUUID();
        when(gameSessionRepository.findById(unknownId)).thenReturn(Optional.empty());

        assertThrows(
                GameSessionNotFoundException.class,
                () -> gameProgressService.getProgressBySessionId(unknownId)
        );
    }

    /**
     * Completes a stop point and unlocks the next stop point.
     * @param session the session to complete
     * @param stopPointIndex the index of the stop point to complete
     */
    private void completeStopPoint(GameSession session, int stopPointIndex) {
        var stopPoint = session.getStopPoints().get(stopPointIndex);
        stopPoint.unlock();
        stopPoint.getTasks().forEach(task -> {
            task.unlock();
            task.complete();
        });
        stopPoint.complete();
        if (stopPointIndex + 1 < session.getStopPoints().size()) {
            session.getStopPoints().get(stopPointIndex + 1).unlock();
        }
    }

    /**
     * Prepares the final boss for the last task.
     * @param session the session to prepare
     */
    private void prepareFinalBossForLastTask(GameSession session) {
        var finalBoss = session.getStopPoints().get(3);
        finalBoss.unlock();
        for (int i = 0; i < 4; i++) {
            finalBoss.getTasks().get(i).unlock();
            finalBoss.getTasks().get(i).complete();
        }
    }
}
