package edu.ntnu.idi.idatt.idatt2106_2026_09.game.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the progress of a single stop point in the game.
 * 
 * A stop point contains multiple tasks that must be completed
 * in order to progress further in the game.
 */
public class StopPointProgress {
    private final String name;
    private boolean unlocked;
    private boolean completed;
    private final List<TaskProgress> tasks;

    /**
     * Creates a stop point with a given name and initial unlock state.
     *
     * @param name name of the stop point
     * @param unlocked whether the stop point is initially unlocked
     */
    public StopPointProgress(String name, boolean unlocked) {
        this.name = name;
        this.unlocked = unlocked;
        this.completed = false;
        this.tasks = new ArrayList<>();

        this.tasks.add(new TaskProgress(1, true));
        this.tasks.add(new TaskProgress(2, false));
        this.tasks.add(new TaskProgress(3, false));
    }

    /**
     * Returns the name of the stop point.
     *
     * @return stop point name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns whether the stop point is unlocked.
     *
     * @return true if unlocked, false otherwise
     */
    public boolean isUnlocked() {
        return unlocked;
    }

    /**
     * Returns whether the stop point is completed.
     *
     * @return true if completed, false otherwise
     */
    public boolean isCompleted() {
        return completed;
    }

    /**
     * Returns the tasks belonging to this stop point.
     *
     * @return list of TaskProgress
     */
    public List<TaskProgress> getTasks() {
        return tasks;
    }

    /**
     * Unlocks the stop point.
     */
    public void unlock() {
        this.unlocked = true;
    }

    /**
     * Marks the stop point as completed.
     */
    public void complete() {
        this.completed = true;
    }
}