package edu.ntnu.idi.idatt.idatt2106_2026_09.game.model;

public class TaskProgress {
    private final int taskNumber;
    private boolean unlocked;
    private boolean completed;

    public TaskProgress(int taskNumber, boolean unlocked) {
        this.taskNumber = taskNumber;
        this.unlocked = unlocked;
        this.completed = false;
    }

    public int getTaskNumber() {
        return taskNumber;
    }

    public boolean isUnlocked() {
        return unlocked;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void unlock() {
        this.unlocked = true;
    }

    public void complete() {
        this.completed = true;
    }
}