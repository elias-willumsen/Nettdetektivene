package edu.ntnu.idi.idatt.idatt2106_2026_09.game.model;

/**
 * Represents the progress of a single task within a stop point.
 */
public class TaskProgress {
    private final int taskNumber;
    private boolean unlocked;
    private boolean completed;

    /**
     * Creates a task with a given number and unlock state.
     *
     * @param taskNumber the task number (1-based index)
     * @param unlocked whether the task is initially unlocked
     */
    public TaskProgress(int taskNumber, boolean unlocked) {
        this.taskNumber = taskNumber;
        this.unlocked = unlocked;
        this.completed = false;
    }

    /**
     * Returns the task number.
     *
     * @return task number
     */
    public int getTaskNumber() {
        return taskNumber;
    }

    /**
     * Returns whether the task is unlocked.
     *
     * @return true if unlocked, false otherwise
     */
    public boolean isUnlocked() {
        return unlocked;
    }

    /**
     * Returns whether the task is completed.
     *
     * @return true if completed, false otherwise
     */
    public boolean isCompleted() {
        return completed;
    }

    /**
     * Unlocks the task.
     */
    public void unlock() {
        this.unlocked = true;
    }

    /**
     * Marks the task as completed.
     */
    public void complete() {
        this.completed = true;
    }
}