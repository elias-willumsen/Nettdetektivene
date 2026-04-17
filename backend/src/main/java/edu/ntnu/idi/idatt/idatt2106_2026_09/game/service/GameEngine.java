package edu.ntnu.idi.idatt.idatt2106_2026_09.game.service;

import edu.ntnu.idi.idatt.idatt2106_2026_09.game.model.GameSession;
import edu.ntnu.idi.idatt.idatt2106_2026_09.game.model.StopPointProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.game.model.TaskProgress;


public class GameEngine {
    public void startGame(GameSession session) {
        session.start();
    }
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