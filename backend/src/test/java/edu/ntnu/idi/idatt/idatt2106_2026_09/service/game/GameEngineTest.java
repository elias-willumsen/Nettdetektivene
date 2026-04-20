package edu.ntnu.idi.idatt.idatt2106_2026_09.service.game;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.GameSession;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.GameStatus;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.StopPointProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.TaskProgress;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for GameEngine.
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

    @Test
    void newSession_shouldTrackPlayerProgress() {
        assertNotNull(session.getId());
        assertEquals(GameStatus.NOT_STARTED, session.getStatus());
        assertNotNull(session.getStopPoints());
        assertFalse(session.getStopPoints().isEmpty());
    }

    @Test
    void session_shouldSupportMultipleStopPoints() {
        List<StopPointProgress> stopPoints = session.getStopPoints();

        assertEquals(3, stopPoints.size());
        assertEquals("Nyhetskvartalet", stopPoints.get(0).getName());
        assertEquals("Fotografen", stopPoints.get(1).getName());
        assertEquals("Postkontoret", stopPoints.get(2).getName());
    }

    @Test
    void eachStopPoint_shouldContainThreeTasks() {
        for (StopPointProgress stopPoint : session.getStopPoints()) {
            assertEquals(3, stopPoint.getTasks().size());
        }
    }

    @Test
    void onlyFirstStopPoint_shouldBeUnlockedInitially() {
        List<StopPointProgress> stopPoints = session.getStopPoints();

        assertTrue(stopPoints.get(0).isUnlocked());
        assertFalse(stopPoints.get(1).isUnlocked());
        assertFalse(stopPoints.get(2).isUnlocked());
    }

    @Test
    void firstTaskInEachStopPoint_shouldBeUnlockedInitially() {
        for (StopPointProgress stopPoint : session.getStopPoints()) {
            List<TaskProgress> tasks = stopPoint.getTasks();

            assertTrue(tasks.get(0).isUnlocked());
            assertFalse(tasks.get(1).isUnlocked());
            assertFalse(tasks.get(2).isUnlocked());
        }
    }

    @Test
    void startGame_shouldSetSessionStatusToInProgress() {
        gameEngine.startGame(session);

        assertEquals(GameStatus.IN_PROGRESS, session.getStatus());
    }

    @Test
    void completeTask_withCorrectAnswer_shouldMarkTaskAsCompleted() {
        gameEngine.startGame(session);

        boolean result = gameEngine.completeTask(session, 0, 1, true);

        assertTrue(result);
        assertTrue(session.getStopPoints().get(0).getTasks().get(0).isCompleted());
    }

    @Test
    void completeTask_withCorrectAnswer_shouldUnlockNextTask() {
        gameEngine.startGame(session);

        boolean result = gameEngine.completeTask(session, 0, 1, true);

        assertTrue(result);
        assertTrue(session.getStopPoints().get(0).getTasks().get(1).isUnlocked());
    }

    @Test
    void completeTask_withIncorrectAnswer_shouldRequireRetry() {
        gameEngine.startGame(session);

        boolean result = gameEngine.completeTask(session, 0, 1, false);

        assertFalse(result);
        assertFalse(session.getStopPoints().get(0).getTasks().get(0).isCompleted());
        assertFalse(session.getStopPoints().get(0).getTasks().get(1).isUnlocked());
    }

    @Test
    void completeTask_shouldNotAllowLockedTaskToBeCompleted() {
        gameEngine.startGame(session);

        boolean result = gameEngine.completeTask(session, 0, 2, true);

        assertFalse(result);
        assertFalse(session.getStopPoints().get(0).getTasks().get(1).isCompleted());
    }

    @Test
    void completingAllTasksInStopPoint_shouldCompleteStopPoint() {
        gameEngine.startGame(session);

        gameEngine.completeTask(session, 0, 1, true);
        gameEngine.completeTask(session, 0, 2, true);
        boolean result = gameEngine.completeTask(session, 0, 3, true);

        assertTrue(result);
        assertTrue(session.getStopPoints().get(0).isCompleted());
    }

    @Test
    void completingStopPoint_shouldUnlockNextStopPoint() {
        gameEngine.startGame(session);

        gameEngine.completeTask(session, 0, 1, true);
        gameEngine.completeTask(session, 0, 2, true);
        gameEngine.completeTask(session, 0, 3, true);

        assertTrue(session.getStopPoints().get(1).isUnlocked());
    }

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

    @Test
    void completeTask_shouldNotAllowAlreadyCompletedTask() {
        gameEngine.startGame(session);

        // complete first task
        assertTrue(gameEngine.completeTask(session, 0, 1, true));

        // try again
        boolean result = gameEngine.completeTask(session, 0, 1, true);

        assertFalse(result);
    }

    @Test
    void completeTask_shouldNotAllowLockedStopPoint() {
        gameEngine.startGame(session);

        // stop point 1 is locked to begin with
        boolean result = gameEngine.completeTask(session, 1, 1, true);

        assertFalse(result);
    }

    @Test
    void completeTask_shouldHandleInvalidTaskNumber() {
        gameEngine.startGame(session);

        boolean result = gameEngine.completeTask(session, 0, 0, true);

        assertFalse(result);
    }

@Test
    void completeTask_shouldHandleTaskNumberOutOfBounds() {
        gameEngine.startGame(session);
    
        boolean result = gameEngine.completeTask(session, 0, 10, true);
    
        assertFalse(result);
    }
}