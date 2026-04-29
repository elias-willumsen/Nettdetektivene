package edu.ntnu.idi.idatt.idatt2106_2026_09.service.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.TaskAttemptRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game.TaskAttemptResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game.StopPointLockedException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game.TaskAlreadyCompletedException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game.TaskLockedException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.GameSession;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.StopPointProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.TaskProgress;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Core game engine responsible for all task progression logic.
 *
 * <p>This service enforces every progression rule from the acceptance criteria:</p>
 * <ul>
 *   <li>A stop point must be unlocked before its tasks can be attempted.</li>
 *   <li>Tasks within a stop point unlock sequentially.</li>
 *   <li>An incorrect answer blocks progression and returns actionable feedback.</li>
 *   <li>The pupil may retry a failed task an unlimited number of times.</li>
 *   <li>A stop point is completed only when all three tasks are done.</li>
 *   <li>Completing a stop point unlocks the next one.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class GameEngine {

    private final TaskFeedbackProvider feedbackProvider;

    /**
     * Starts a game session by transitioning it to IN_PROGRESS.
     *
     * @param session the game session to start
     */
    public void startGame(GameSession session) {
        session.start();
    }

    /**
     * Processes a pupil's task attempt and returns detailed feedback.
     *
     * <p>Validates all preconditions in the following order:
     * stop point bounds → stop point locked → task bounds →
     * task locked → task already completed.
     * Precondition violations throw typed exceptions so the global
     * exception handler can return appropriate HTTP status codes.</p>
     *
     * <p>On an incorrect answer, the pupil receives an explanation of
     * what went wrong and {@code canRetry=true}, so the frontend can
     * present the "prøv igjen" option without unlocking the next task.</p>
     *
     * @param session the current game session
     * @param request the task attempt containing stop point index, task number,
     *                correctness flag, and optional feedback key
     * @return a {@link TaskAttemptResponse} with success flag, pupil-facing
     *         message, error explanation, and state-change flags
     * @throws IllegalArgumentException    if stop point index or task number is out of range
     * @throws StopPointLockedException    if the target stop point is not yet unlocked
     * @throws TaskLockedException         if the target task is not yet unlocked
     * @throws TaskAlreadyCompletedException if the task has already been completed
     */
    public TaskAttemptResponse attemptTask(GameSession session, TaskAttemptRequest request) {
        int stopPointIndex = request.stopPointIndex();
        int taskNumber     = request.taskNumber();
        boolean correct    = request.correct();
        String feedbackKey = request.feedbackKey();

        List<StopPointProgress> stopPoints = session.getStopPoints();

        if (stopPointIndex < 0 || stopPointIndex >= stopPoints.size()) {
            throw new IllegalArgumentException(
                    "stopPointIndex " + stopPointIndex + " is out of range (0–" + (stopPoints.size() - 1) + ").");
        }

        StopPointProgress stopPoint = stopPoints.get(stopPointIndex);

        if (!stopPoint.isUnlocked()) {
            throw new StopPointLockedException(stopPointIndex);
        }

        if (taskNumber < 1 || taskNumber > stopPoint.getTasks().size()) {
            throw new IllegalArgumentException(
                    "taskNumber " + taskNumber + " is out of range (1–" + stopPoint.getTasks().size() + ").");
        }

        TaskProgress task = stopPoint.getTasks().get(taskNumber - 1);

        if (!task.isUnlocked()) {
            throw new TaskLockedException(taskNumber);
        }

        if (task.isCompleted()) {
            return new TaskAttemptResponse(
                    true,
                    "Du har allerede fullført denne oppgaven.",
                    null,
                    false,
                    false,
                    stopPoint.isCompleted(),
                    session.getStatus() != null && session.getStatus().name().equals("COMPLETED")
            );
        }

        // Incorrect answer: inform the pupil and allow unlimited retries
        if (!correct) {
            String explanation = feedbackProvider.getExplanation(feedbackKey);
            return new TaskAttemptResponse(
                    false,
                    "Ikke riktig - prøv igjen!",
                    explanation,
                    true,
                    false,
                    false,
                    false
            );
        }

        // Correct answer: advance progression
        task.complete();

        boolean nextTaskUnlocked = false;
        if (taskNumber < stopPoint.getTasks().size()) {
            stopPoint.getTasks().get(taskNumber).unlock();
            nextTaskUnlocked = true;
        }

        boolean allTasksCompleted = stopPoint.getTasks().stream()
                .allMatch(TaskProgress::isCompleted);

        boolean stopPointCompleted = false;
        boolean gameCompleted      = false;

        if (allTasksCompleted) {
            stopPoint.complete();
            stopPointCompleted = true;

            if (stopPointIndex + 1 < stopPoints.size()) {
                stopPoints.get(stopPointIndex + 1).unlock();
            } else {
                session.complete();
                gameCompleted = true;
            }
        }

        return new TaskAttemptResponse(
                true,
                stopPointCompleted
                        ? "Bra jobba! Du har fullført " + stopPoint.getName() + "!"
                        : "Riktig svar! Fortsett til neste oppgave.",
                null,
                false,
                nextTaskUnlocked,
                stopPointCompleted,
                gameCompleted
        );
    }

    /**
     * Backward-compatible helper kept for existing callers that only need
     * a boolean result (e.g. earlier unit tests).
     *
     * @param session        the current game session
     * @param stopPointIndex zero-based stop point index
     * @param taskNumber     one-based task number
     * @param correct        whether the answer was correct
     * @return true if the task was successfully completed
     */
    public boolean completeTask(GameSession session, int stopPointIndex, int taskNumber, boolean correct) {
        if (session == null) return false;
        List<StopPointProgress> stopPoints = session.getStopPoints();
        if (stopPointIndex < 0 || stopPointIndex >= stopPoints.size()) return false;
        StopPointProgress stopPoint = stopPoints.get(stopPointIndex);
        if (!stopPoint.isUnlocked()) return false;
        if (taskNumber < 1 || taskNumber > stopPoint.getTasks().size()) return false;
        TaskProgress task = stopPoint.getTasks().get(taskNumber - 1);
        if (!task.isUnlocked() || task.isCompleted()) return false;
        if (!correct) return false;
        task.complete();
        if (taskNumber < stopPoint.getTasks().size()) {
            stopPoint.getTasks().get(taskNumber).unlock();
        }
        boolean allDone = stopPoint.getTasks().stream().allMatch(TaskProgress::isCompleted);
        if (allDone) {
            stopPoint.complete();
            if (stopPointIndex + 1 < stopPoints.size()) {
                stopPoints.get(stopPointIndex + 1).unlock();
            } else {
                session.complete();
            }
        }
        return true;
    }
}
