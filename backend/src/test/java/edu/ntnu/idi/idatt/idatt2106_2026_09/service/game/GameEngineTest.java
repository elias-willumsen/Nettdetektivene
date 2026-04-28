package edu.ntnu.idi.idatt.idatt2106_2026_09.service.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.GameStatus;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.GameSession;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.StopPointProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.TaskProgress;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link GameEngine} using the backward-compatible
 * {@link GameEngine#completeTask} helper.
 *
 * <p>These tests verify the core progression rules of the game:</p>
 * <ul>
 *   <li>Session initialisation and status transitions</li>
 *   <li>Sequential unlocking of stop points and tasks</li>
 *   <li>Correct / incorrect answer handling</li>
 *   <li>Stop-point and game completion</li>
 *   <li>Guard conditions for invalid or already-completed tasks</li>
 * </ul>
 *
 * @see GameEngineAttemptTaskTest for tests covering the full
 *      {@link GameEngine#attemptTask} flow with rich feedback responses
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

    // Session initialisation

    /**
     * A freshly created session must have a non-null UUID, start in
     * {@code NOT_STARTED} status, and contain at least one stop point.
     */
    @Test
    void newSession_shouldTrackPlayerProgress() {
        assertNotNull(session.getId());
        assertEquals(GameStatus.NOT_STARTED, session.getStatus());
        assertNotNull(session.getStopPoints());
        assertFalse(session.getStopPoints().isEmpty());
    }

    /**
     * A session must expose the stop points with the expected names
     * in the correct order.
     */
    @Test
    void session_shouldSupportMultipleStopPoints() {
        List<StopPointProgress> stopPoints = session.getStopPoints();

        assertEquals(4, stopPoints.size());
        assertEquals("Nyhetskvartalet", stopPoints.get(0).getName());
        assertEquals("Fotografen", stopPoints.get(1).getName());
        assertEquals("Postkontoret", stopPoints.get(2).getName());
        assertEquals("Datasenteret", stopPoints.get(3).getName());
    }

    /**
     * Every stop point must be pre-populated with the right amout of tasks
     */
    @Test
    void eachStopPoint_shouldContainExpectedNumberOfTasks() {
        assertEquals(3, session.getStopPoints().get(0).getTasks().size());
        assertEquals(3, session.getStopPoints().get(1).getTasks().size());
        assertEquals(3, session.getStopPoints().get(2).getTasks().size());
        assertEquals(5, session.getStopPoints().get(3).getTasks().size());
    }

    // Initial unlock state

    /**
     * Only the first stop point must be unlocked at the start of a session;
     * all others must be locked.
     */
    @Test
    void onlyFirstStopPoint_shouldBeUnlockedInitially() {
        List<StopPointProgress> stopPoints = session.getStopPoints();

        assertTrue(stopPoints.get(0).isUnlocked());
        assertFalse(stopPoints.get(1).isUnlocked());
        assertFalse(stopPoints.get(2).isUnlocked());
    }

    /**
     * For every stop point, only the first task must be unlocked initially;
     * tasks 2 and 3 must remain locked until the preceding task is completed.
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

    // startGame

    /**
     * Calling {@link GameEngine#startGame} must transition the session status
     * from {@code NOT_STARTED} to {@code IN_PROGRESS}.
     */
    @Test
    void startGame_shouldSetSessionStatusToInProgress() {
        gameEngine.startGame(session);

        assertEquals(GameStatus.IN_PROGRESS, session.getStatus());
    }

    // completeTask: correct answers

    /**
     * A correct answer on an unlocked task must mark it as completed
     * and return {@code true}.
     */
    @Test
    void completeTask_withCorrectAnswer_shouldMarkTaskAsCompleted() {
        gameEngine.startGame(session);

        boolean result = gameEngine.completeTask(session, 0, 1, true);

        assertTrue(result);
        assertTrue(session.getStopPoints().getFirst().getTasks().getFirst().isCompleted());
    }

    /**
     * A correct answer must unlock the next task in the same stop point.
     */
    @Test
    void completeTask_withCorrectAnswer_shouldUnlockNextTask() {
        gameEngine.startGame(session);

        boolean result = gameEngine.completeTask(session, 0, 1, true);

        assertTrue(result);
        assertTrue(session.getStopPoints().getFirst().getTasks().get(1).isUnlocked());
    }

    // completeTask: incorrect answers

    /**
     * An incorrect answer must return {@code false}, leave the task incomplete,
     * and keep the next task locked.
     */
    @Test
    void completeTask_withIncorrectAnswer_shouldRequireRetry() {
        gameEngine.startGame(session);

        boolean result = gameEngine.completeTask(session, 0, 1, false);

        assertFalse(result);
        assertFalse(session.getStopPoints().getFirst().getTasks().getFirst().isCompleted());
        assertFalse(session.getStopPoints().getFirst().getTasks().get(1).isUnlocked());
    }

    // completeTask: guard conditions

    /**
     * Attempting a locked task (task 2 before task 1 is completed) must return
     * {@code false} and leave the task uncompleted.
     */
    @Test
    void completeTask_shouldNotAllowLockedTaskToBeCompleted() {
        gameEngine.startGame(session);

        boolean result = gameEngine.completeTask(session, 0, 2, true);

        assertFalse(result);
        assertFalse(session.getStopPoints().getFirst().getTasks().get(1).isCompleted());
    }

    /**
     * Re-completing an already completed task must return {@code false}.
     */
    @Test
    void completeTask_shouldNotAllowAlreadyCompletedTask() {
        gameEngine.startGame(session);

        assertTrue(gameEngine.completeTask(session, 0, 1, true));

        boolean result = gameEngine.completeTask(session, 0, 1, true);

        assertFalse(result);
    }

    /**
     * Attempting a task in a locked stop point must return {@code false}.
     */
    @Test
    void completeTask_shouldNotAllowLockedStopPoint() {
        gameEngine.startGame(session);

        boolean result = gameEngine.completeTask(session, 1, 1, true);

        assertFalse(result);
    }

    /**
     * A task number of 0 (below the valid range of 1-3) must return {@code false}.
     */
    @Test
    void completeTask_shouldHandleInvalidTaskNumber() {
        gameEngine.startGame(session);

        boolean result = gameEngine.completeTask(session, 0, 0, true);

        assertFalse(result);
    }

    /**
     * A task number above the number of tasks in the stop point must return
     * {@code false}.
     */
    @Test
    void completeTask_shouldHandleTaskNumberOutOfBounds() {
        gameEngine.startGame(session);

        boolean result = gameEngine.completeTask(session, 0, 10, true);

        assertFalse(result);
    }

    // Stop-point and game completion

    /**
     * Completing all three tasks in a stop point must mark the stop point as
     * completed and return {@code true} on the final task.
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
     * Completing a stop point must unlock the next stop point.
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
     * Stop points must unlock one at a time in sequential order, completing
     * stop point 0 unlocks stop point 1 but not stop point 2.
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
     * Completing all tasks across all stop points must set the session status
     * to {@code COMPLETED}.
     */
    @Test
    void completingLastStopPoint_shouldCompleteWholeGame() {
        gameEngine.startGame(session);

        for (int stopPointIndex = 0; stopPointIndex < session.getStopPoints().size(); stopPointIndex++) {
            int taskCount = session.getStopPoints().get(stopPointIndex).getTasks().size();

            for (int taskNumber = 1; taskNumber <= taskCount; taskNumber++) {
                assertTrue(gameEngine.completeTask(session, stopPointIndex, taskNumber, true));
            }
        }

        assertEquals(GameStatus.COMPLETED, session.getStatus());
    }
}
