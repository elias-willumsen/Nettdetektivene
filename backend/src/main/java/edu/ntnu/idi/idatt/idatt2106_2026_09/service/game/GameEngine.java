package edu.ntnu.idi.idatt.idatt2106_2026_09.service.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.GameSession;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.StopPointProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.TaskProgress;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Core game logic engine responsible for handling game progression.
 * This class manages task completion, unlocking logic, and progression
 * through stop points in a game session.
 */
@Service
@RequiredArgsConstructor
public class GameEngine {

    /**
     * Starts a game session.
     *
     * @param session the game session to start
     */
    public void startGame(GameSession session) {
        session.start();
    }

    /**
     * Attempts to complete a task within a stop point.
     *
     * The method enforces all game rules:
     * -Stop point must be unlocked
     * -Task must be unlocked
     * -Task must not already be completed
     * -Answer must be correct
     * -Tasks unlock sequentially
     * -Stop points unlock when completed
     *
     * @param session the current game session
     * @param stopPointIndex index of the stop point
     * @param taskNumber task number (1-based)
     * @param correct whether the player's answer is correct
     * @return true if task was successfully completed, false otherwise
     */
    public boolean completeTask(GameSession session, int stopPointIndex, int taskNumber, boolean correct) {
        if (session == null) {
            return false;
        }
        if (stopPointIndex < 0 || stopPointIndex >= session.getStopPoints().size()) {
            return false;
        }

        StopPointProgress stopPoint = session.getStopPoints().get(stopPointIndex);
        if (!stopPoint.isUnlocked()) {
            return false;
        }

        if (taskNumber < 1 || taskNumber > stopPoint.getTasks().size()){
            return false;
        }

        TaskProgress task = stopPoint.getTasks().get(taskNumber - 1);
        if (!task.isUnlocked()) {
            return false;
        }

        if (task.isCompleted()) {
            return false;
        }
        
        if (!correct) {
            return false;
        }
        task.complete();
        if (taskNumber < stopPoint.getTasks().size()) {
            stopPoint.getTasks().get(taskNumber).unlock();
        }
        boolean allTasksCompleted = stopPoint.getTasks().stream().allMatch(TaskProgress::isCompleted);
        if (allTasksCompleted) {
            stopPoint.complete();
            if (stopPointIndex + 1 < session.getStopPoints().size()) {
                session.getStopPoints().get(stopPointIndex + 1).unlock();
            } else {
                session.complete();
            }
        }
        return true;
    }
}