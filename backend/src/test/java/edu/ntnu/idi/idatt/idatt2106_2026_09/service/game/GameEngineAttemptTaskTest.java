package edu.ntnu.idi.idatt.idatt2106_2026_09.service.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.TaskAttemptRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.TaskAttemptResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game.StopPointLockedException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game.TaskLockedException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.GameStatus;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.GameSession;

/**
 * Unit tests for {@link GameEngine#attemptTask} covering the acceptance criteria
 * of issue #3: game progression logic / task feedback.
 *
 * <p>Each test method maps directly to one or more acceptance criteria so that
 * reviewers can trace from requirement to test.</p>
 */
class GameEngineAttemptTaskTest {

    private GameEngine gameEngine;
    private GameSession session;

    @BeforeEach
    void setUp() {
        TaskFeedbackProvider feedbackProvider = new TaskFeedbackProvider();
        gameEngine = new GameEngine(feedbackProvider);
        session = new GameSession();
        gameEngine.startGame(session);
    }

    // AC: incorrect answer does not unlock next task

    /**
     * Ensures that an incorrect answer does not unlock the next task.
     */
    @Test
    void incorrectAnswer_shouldReturnSuccessFalse() {
        TaskAttemptRequest request = new TaskAttemptRequest(0, 1, false, null);

        TaskAttemptResponse response = gameEngine.attemptTask(session, request);

        assertFalse(response.success());
    }

    /**
     * Ensures that an incorrect answer does not unlock the next task.
     */
    @Test
    void incorrectAnswer_shouldNotUnlockNextTask() {
        TaskAttemptRequest request = new TaskAttemptRequest(0, 1, false, null);

        gameEngine.attemptTask(session, request);

        assertFalse(session.getStopPoints().get(0).getTasks().get(1).isUnlocked());
    }

    /**
     * Ensures that an incorrect answer does not complete the task.
     */
    @Test
    void incorrectAnswer_shouldNotCompleteTask() {
        TaskAttemptRequest request = new TaskAttemptRequest(0, 1, false, null);

        gameEngine.attemptTask(session, request);

        assertFalse(session.getStopPoints().get(0).getTasks().get(0).isCompleted());
    }

    // AC: pupil is informed to retry

    /**
     * Ensures that the pupil is informed that they need to retry the task.
     */
    @Test
    void incorrectAnswer_shouldReturnRetryMessage() {
        TaskAttemptRequest request = new TaskAttemptRequest(0, 1, false, null);

        TaskAttemptResponse response = gameEngine.attemptTask(session, request);

        assertNotNull(response.message());
        assertFalse(response.message().isBlank());
    }

    /**
     * Ensures that the pupil is informed that they need to retry the task.
     */
    @Test
    void incorrectAnswer_shouldSetCanRetryTrue() {
        TaskAttemptRequest request = new TaskAttemptRequest(0, 1, false, null);

        TaskAttemptResponse response = gameEngine.attemptTask(session, request);

        assertTrue(response.canRetry());
    }

    // AC: pupil receives explanation of what went wron

    /**
     * Ensures that the pupil receives an explanation of what went wrong.
     */
    @Test
    void incorrectAnswer_withKnownFeedbackKey_shouldReturnSpecificExplanation() {
        TaskAttemptRequest request = new TaskAttemptRequest(0, 1, false, "CLICKED_SUSPICIOUS_LINK");

        TaskAttemptResponse response = gameEngine.attemptTask(session, request);

        assertNotNull(response.explanation());
        assertFalse(response.explanation().isBlank());
        // Explanation should mention the specific mistake
        assertTrue(response.explanation().contains("lenke"));
    }

    /**
     * Ensures that the pupil receives a fallback explanation if the feedback key is unknown.
     */
    @Test
    void incorrectAnswer_withNullFeedbackKey_shouldReturnFallbackExplanation() {
        TaskAttemptRequest request = new TaskAttemptRequest(0, 1, false, null);

        TaskAttemptResponse response = gameEngine.attemptTask(session, request);

        assertNotNull(response.explanation());
        assertFalse(response.explanation().isBlank());
    }

    /**
     * Ensures that the pupil receives a fallback explanation if the feedback key is unknown.
     */
    @Test
    void incorrectAnswer_withUnknownFeedbackKey_shouldReturnFallbackExplanation() {
        TaskAttemptRequest request = new TaskAttemptRequest(0, 1, false, "NONEXISTENT_KEY");

        TaskAttemptResponse response = gameEngine.attemptTask(session, request);

        assertNotNull(response.explanation());
        assertFalse(response.explanation().isBlank());
    }

    // AC: correct answer returns success and null explanation

    /**
     * Ensures that a correct answer returns success and null explanation.
     */
    @Test
    void correctAnswer_shouldReturnSuccessTrue() {
        TaskAttemptRequest request = new TaskAttemptRequest(0, 1, true, null);

        TaskAttemptResponse response = gameEngine.attemptTask(session, request);

        assertTrue(response.success());
    }

    /**
     * Ensures that a correct answer returns success and null explanation.
     */
    @Test
    void correctAnswer_shouldReturnNullExplanation() {
        TaskAttemptRequest request = new TaskAttemptRequest(0, 1, true, null);

        TaskAttemptResponse response = gameEngine.attemptTask(session, request);

        assertNull(response.explanation());
    }

    /**
     * Ensures that a correct answer does not require a retry.
     */
    @Test
    void correctAnswer_shouldSetCanRetryFalse() {
        TaskAttemptRequest request = new TaskAttemptRequest(0, 1, true, null);

        TaskAttemptResponse response = gameEngine.attemptTask(session, request);

        assertFalse(response.canRetry());
    }

    // AC: unlimited retries, pupil can retry after failing

    /**
     * Ensures that the pupil can retry after failing an incorrect answer.
     */
    @Test
    void incorrectAnswer_thenCorrectAnswer_shouldSucceedOnRetry() {
        TaskAttemptRequest wrong   = new TaskAttemptRequest(0, 1, false, null);
        TaskAttemptRequest correct = new TaskAttemptRequest(0, 1, true,  null);

        TaskAttemptResponse firstAttempt  = gameEngine.attemptTask(session, wrong);
        TaskAttemptResponse secondAttempt = gameEngine.attemptTask(session, correct);

        assertFalse(firstAttempt.success());
        assertTrue(secondAttempt.success());
    }

    /**
     * Ensures that the pupil can retry after failing an incorrect answer.
     */
    @Test
    void multipleIncorrectAnswers_shouldAllReturnCanRetryTrue() {
        TaskAttemptRequest wrong = new TaskAttemptRequest(0, 1, false, null);

        for (int i = 0; i < 5; i++) {
            TaskAttemptResponse response = gameEngine.attemptTask(session, wrong);
            assertFalse(response.success(), "Attempt " + (i + 1) + " should fail");
            assertTrue(response.canRetry(), "Attempt " + (i + 1) + " should allow retry");
        }
    }

    // AC: correct answer unlocks next task

    /**
     * Ensures that a correct answer unlocks the next task.
     */
    @Test
    void correctAnswer_shouldUnlockNextTask() {
        TaskAttemptRequest request = new TaskAttemptRequest(0, 1, true, null);

        TaskAttemptResponse response = gameEngine.attemptTask(session, request);

        assertTrue(response.nextTaskUnlocked());
        assertTrue(session.getStopPoints().getFirst().getTasks().get(1).isUnlocked());
    }

    /**
     * Ensures that a correct answer unlocks the next task.
     */
    @Test
    void correctAnswer_onLastTask_shouldNotReportNextTaskUnlocked() {
        // Complete tasks 1 and 2 first
        gameEngine.attemptTask(session, new TaskAttemptRequest(0, 1, true, null));
        gameEngine.attemptTask(session, new TaskAttemptRequest(0, 2, true, null));

        TaskAttemptResponse response = gameEngine.attemptTask(session, new TaskAttemptRequest(0, 3, true, null));

        assertFalse(response.nextTaskUnlocked());
    }

    // AC: completing stop point / game

    /**
     * Ensures that completing a stop point unlocks the next stop point.
     */
    @Test
    void completingAllTasks_shouldReportStopPointCompleted() {
        gameEngine.attemptTask(session, new TaskAttemptRequest(0, 1, true, null));
        gameEngine.attemptTask(session, new TaskAttemptRequest(0, 2, true, null));

        TaskAttemptResponse response = gameEngine.attemptTask(session, new TaskAttemptRequest(0, 3, true, null));

        assertTrue(response.stopPointCompleted());
    }

    /**
     * Ensures that completing all tasks across all stop points marks the game as completed.
     */
    @Test
    void completingLastStopPoint_shouldReportGameCompleted() {
        completeStopPoint(0);
        completeStopPoint(1);
        completeStopPoint(2);
    
        gameEngine.attemptTask(session, new TaskAttemptRequest(3, 1, true, null));
        gameEngine.attemptTask(session, new TaskAttemptRequest(3, 2, true, null));
        gameEngine.attemptTask(session, new TaskAttemptRequest(3, 3, true, null));
        gameEngine.attemptTask(session, new TaskAttemptRequest(3, 4, true, null));
        TaskAttemptResponse response = gameEngine.attemptTask(session, new TaskAttemptRequest(3, 4, true, null));
    
        assertTrue(response.gameCompleted());
        assertEquals(GameStatus.COMPLETED, session.getStatus());
    }

    // AC: exceptions for invalid state

    /**
     * Ensures that attempting to complete a stop point that is not yet completed throws an exception.
     */
    @Test
    void attemptTask_onLockedStopPoint_shouldThrowStopPointLockedException() {
        TaskAttemptRequest request = new TaskAttemptRequest(1, 1, true, null);

        assertThrows(StopPointLockedException.class,
                () -> gameEngine.attemptTask(session, request));
    }

    /**
     * Ensures that attempting to complete a task that is not yet completed throws an exception.
     */
    @Test
    void attemptTask_onLockedTask_shouldThrowTaskLockedException() {
        TaskAttemptRequest request = new TaskAttemptRequest(0, 2, true, null);

        assertThrows(TaskLockedException.class,
                () -> gameEngine.attemptTask(session, request));
    }

    /**
     * Ensures that attempting to complete a task that is already completed returns success without changing progress.
     */
    @Test
    void attemptTask_onAlreadyCompletedTask_shouldReturnSuccessWithoutChangingProgress() {
        gameEngine.attemptTask(session, new TaskAttemptRequest(0, 1, true, null));

        TaskAttemptResponse response =
                gameEngine.attemptTask(session, new TaskAttemptRequest(0, 1, true, null));

        assertTrue(response.success());
        assertFalse(response.nextTaskUnlocked());
        assertFalse(response.stopPointCompleted());
        assertFalse(response.gameCompleted());
    }

    /**
     * Ensures that attempting to complete a task that is already completed returns success without changing progress.
     */
    @Test
    void attemptTask_withInvalidStopPointIndex_shouldThrowIllegalArgumentException() {
        TaskAttemptRequest request = new TaskAttemptRequest(99, 1, true, null);

        assertThrows(IllegalArgumentException.class,
                () -> gameEngine.attemptTask(session, request));
    }

    /**
     * Ensures that attempting to complete a task with an invalid task number throws an exception.
     */
    @Test
    void attemptTask_withTaskNumberZero_shouldThrowIllegalArgumentException() {
        TaskAttemptRequest request = new TaskAttemptRequest(0, 0, true, null);

        assertThrows(IllegalArgumentException.class,
                () -> gameEngine.attemptTask(session, request));
    }

    /**
     * Ensures that attempting to complete a task with an invalid task number throws an exception.
     */
    @Test
    void attemptTask_withTaskNumberOutOfBounds_shouldThrowIllegalArgumentException() {
        TaskAttemptRequest request = new TaskAttemptRequest(0, 10, true, null);

        assertThrows(IllegalArgumentException.class,
                () -> gameEngine.attemptTask(session, request));
    }

    // Helper

    /**
     * Completes all three tasks in a stop point.
     * @param stopPointIndex the index of the stop point to complete
     */
    private void completeStopPoint(int stopPointIndex) {
        gameEngine.attemptTask(session, new TaskAttemptRequest(stopPointIndex, 1, true, null));
        gameEngine.attemptTask(session, new TaskAttemptRequest(stopPointIndex, 2, true, null));
        gameEngine.attemptTask(session, new TaskAttemptRequest(stopPointIndex, 3, true, null));
    }
}
