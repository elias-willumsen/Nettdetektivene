package edu.ntnu.idi.idatt.idatt2106_2026_09.model.game;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the progress of a single stop point in the game.
 * A stop point contains multiple tasks that must be completed
 * in order to progress further in the game.
 */
@Getter
@Setter
@NoArgsConstructor
public class StopPointProgress {

    /** The name of the stop point. */
    private String name;

    /** Whether the stop point is unlocked. */
    private boolean unlocked;

    /** Whether the stop point is completed. */
    private boolean completed;

    /** The tasks belonging to this stop point. */
    private List<TaskProgress> tasks = new ArrayList<>();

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