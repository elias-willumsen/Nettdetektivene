package edu.ntnu.idi.idatt.idatt2106_2026_09.service.game;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.GameSession;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.GameStatus;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.StopPointProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.TaskProgress;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link GameEngine}.
 * Verifies progression logic, unlocking rules and edge cases.
 */
class GameEngineTest {

    private GameEngine gameEngine;
    private GameSession session;

    @BeforeEach
    void setUp() {
        TaskFeedbackProvider feedbackProvider = new TaskFeedbackProvider();
        gameEngine = new GameEngine(feedbackProvider);
        session = new GameSession();
    }

    /**
     * Ensures that a player's progress is tracked inn new session
     */
    @Test
    void newSession_shouldTrackPlayerProgress() {
        assertNotNull(session.getId());
        assertEquals(GameStatus.NOT_STARTED, session.getStatus());
        assertNotNull(session.getStopPoints());
        assertFalse(session.getStopPoints().isEmpty());
    }

    /**
     * Ensures that a session should support multiple stop points
     */
    @Test
    void session_shouldSupportMultipleStopPoints() {
        List<StopPointProgress> stopPoints = session.getStopPoints();

        assertEquals(3, stopPoints.size());
        assertEquals("Nyhetskvartalet", stopPoints.get(0).getName());
        assertEquals("Fotografen", stopPoints.get(1).getName());
        assertEquals("Postkontoret", stopPoints.get(2).getName());
    }

    /**
     * Ensures that each stop point should contain three tasks
     */
    @Test
    void eachStopPoint_shouldContainThreeTasks() {
        for (StopPointProgress stopPoint : session.getStopPoints()) {
            assertEquals(3, stopPoint.getTasks().size());
        }
    }

    /**
     * Ensures that only the first ever stop point is unlocked initially
     */
    @Test
    void onlyFirstStopPoint_shouldBeUnlockedInitially() {
        List<StopPointProgress> stopPoints = session.getStopPoints();

        assertTrue(stopPoints.get(0).isUnlocked());
        assertFalse(stopPoints.get(1).isUnlocked());
        assertFalse(stopPoints.get(2).isUnlocked());
    }

    /**
     *  Ensures that for new stop point, only the first tasks is unlocked
     */
    @Test
    void firstTaskInEachStopPoint_shouldBeUnlockedInitially() {
        for (StopPointProgress stopPoint : session.getStopPoints()) {
            List<TaskProgress> tasks = stopPoint.getTasks();

            assertTrue(tasks.get(0).isUnlocked());
            assertFalse(tasks.get(1).isUnlocked());
            assertFalse(tasks.get(2).isUnlocked());
        }
    }

    /**
     * Ensures that game status is in progress when started
     */
    @Test
    void startGame_shouldSetSessionStatusToInProgress() {
        gameEngine.startGame(session);

        assertEquals(GameStatus.IN_PROGRESS, session.getStatus());
    }

    /**
     * Ensures that completed tasks with correct answers should be marked as completed
     */
    @Test
    void completeTask_withCorrectAnswer_shouldMarkTaskAsCompleted() {
        gameEngine.startGame(session);

        boolean result = gameEngine.completeTask(session, 0, 1, true);

        assertTrue(result);
        assertTrue(session.getStopPoints().getFirst().getTasks().getFirst().isCompleted());
    }

    /**
     * Ensures that completed task with correct answers should unlock next task
     */
    @Test
    void completeTask_withCorrectAnswer_shouldUnlockNextTask() {
        gameEngine.startGame(session);

        boolean result = gameEngine.completeTask(session, 0, 1, true);

        assertTrue(result);
        assertTrue(session.getStopPoints().getFirst().getTasks().get(1).isUnlocked());
    }

    /**
     * Ensures that tasks completed with incorrect answers requires retry
     */
    @Test
    void completeTask_withIncorrectAnswer_shouldRequireRetry() {
        gameEngine.startGame(session);

        boolean result = gameEngine.completeTask(session, 0, 1, false);

        assertFalse(result);
        assertFalse(session.getStopPoints().getFirst().getTasks().getFirst().isCompleted());
        assertFalse(session.getStopPoints().getFirst().getTasks().get(1).isUnlocked());
    }

    /**
     * Ensures that locked tasks cannot be unlocked
     */
    @Test
    void completeTask_shouldNotAllowLockedTaskToBeCompleted() {
        gameEngine.startGame(session);

        boolean result = gameEngine.completeTask(session, 0, 2, true);

        assertFalse(result);
        assertFalse(session.getStopPoints().getFirst().getTasks().get(1).isCompleted());
    }

    /**
     * Ensures that completing all tasks in a stop point should render stop point completed
     */
    @Test
    void completingAllTasksInStopPoint_shouldCompleteStopPoint() {
        gameEngine.startGame(session);

        gameEngine.completeTask(session, 0, 1, true);
        gameEngine.completeTask(session, 0, 2, true);
        boolean result = gameEngine.completeTask(session, 0, 3, true);

        assertTrue(result);
        assertTrue(session.getStopPoints().get(0).isCompleted());
    }

    /**
     * Ensures that completing a stop point should unlock the next stop point
     */
    @Test
    void completingStopPoint_shouldUnlockNextStopPoint() {
        gameEngine.startGame(session);

        gameEngine.completeTask(session, 0, 1, true);
        gameEngine.completeTask(session, 0, 2, true);
        gameEngine.completeTask(session, 0, 3, true);

        assertTrue(session.getStopPoints().get(1).isUnlocked());
    }

    /**
     * Ensures that stop points should unlock sequentially
     */
    @Test
    void stopPoints_shouldUnlockSequentially() {
        gameEngine.startGame(session);

        assertFalse(session.getStopPoints().get(1).isCompleted());
        assertFalse(session.getStopPoints().get(2).isUnlocked());

        gameEngine.completeTask(session, 0, 1, true);
        gameEngine.completeTask(session, 0, 2, true);
        gameEngine.completeTask(session, 0, 3, true);

        assertTrue(session.getStopPoints().get(1).isUnlocked());
        assertFalse(session.getStopPoints().get(2).isUnlocked());

        gameEngine.completeTask(session, 1, 1, true);
        gameEngine.completeTask(session, 1, 2, true);
        gameEngine.completeTask(session, 1, 3, true);

        assertTrue(session.getStopPoints().get(2).isUnlocked());
    }

    /**
     * Ensures that completing the last stop point clears the entire game
     */
    @Test
    void completingLastStopPoint_shouldCompleteWholeGame() {
        gameEngine.startGame(session);

        // Stop point 1
        gameEngine.completeTask(session, 0, 1, true);
        gameEngine.completeTask(session, 0, 2, true);
        gameEngine.completeTask(session, 0, 3, true);

        // Stop point 2
        gameEngine.completeTask(session, 1, 1, true);
        gameEngine.completeTask(session, 1, 2, true);
        gameEngine.completeTask(session, 1, 3, true);

        // Stop point 3
        gameEngine.completeTask(session, 2, 1, true);
        gameEngine.completeTask(session, 2, 2, true);
        gameEngine.completeTask(session, 2, 3, true);

        assertEquals(GameStatus.COMPLETED, session.getStatus());
    }

    /**
     * Ensures that completing already completed tasks is invalid
     */
    @Test
    void completeTask_shouldNotAllowAlreadyCompletedTask() {
        gameEngine.startGame(session);

        // complete first task
        assertTrue(gameEngine.completeTask(session, 0, 1, true));

        // try again
        boolean result = gameEngine.completeTask(session, 0, 1, true);

        assertFalse(result);
    }

    /**
     * Ensures that lock stop points should not be completed
     */
    @Test
    void completeTask_shouldNotAllowLockedStopPoint() {
        gameEngine.startGame(session);

        // stop point 1 is locked to begin with
        boolean result = gameEngine.completeTask(session, 1, 1, true);

        assertFalse(result);
    }

    /**
     * Ensures completing invalid task number is handled
     */
    @Test
    void completeTask_shouldHandleInvalidTaskNumber() {
        gameEngine.startGame(session);

        boolean result = gameEngine.completeTask(session, 0, 0, true);

        assertFalse(result);
    }

    /**
     * Ensures that completing task number out of bound should be handled
     */
    @Test
    void completeTask_shouldHandleTaskNumberOutOfBounds() {
        gameEngine.startGame(session);
    
        boolean result = gameEngine.completeTask(session, 0, 10, true);
    
        assertFalse(result);
    }
}