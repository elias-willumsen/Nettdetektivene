package edu.ntnu.idi.idatt.idatt2106_2026_09.game.service;

import edu.ntnu.idi.idatt.idatt2106_2026_09.game.model.GameSession;
import edu.ntnu.idi.idatt.idatt2106_2026_09.game.model.GameStatus;
import edu.ntnu.idi.idatt.idatt2106_2026_09.game.model.StopPointProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.game.model.TaskProgress;

import java.util.List;


public class GameEngine {
    public void startGame(GameSession session) {
        session.start();
    }
    public boolean completeTask(GameSession session, int stopPointIndex, int taskNumber, boolean correct) {
        if (!correct) {
            return false;
        }
        List<StopPointProgress> stopPoints = session.getStopPoints();
        StopPointProgress stopPoint = stopPoints.get(stopPointIndex);
        TaskProgress task = stopPoint.getTasks().get(taskNumber - 1);
        if (!task.isUnlocked() || task.isCompleted()) {
            return false;
        }
        task.complete();
        if (taskNumber < stopPoint.getTasks().size()) {
            stopPoint.getTasks().get(taskNumber).unlock();
        }
        boolean allTasksCompleted = stopPoint.getTasks().stream().allMatch(TaskProgress::isCompleted);
        if (allTasksCompleted) {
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