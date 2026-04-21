package edu.ntnu.idi.idatt.idatt2106_2026_09.model.game;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents the progress of a single task within a stop point.
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class TaskProgress {

    /** The task number (1-based index). */
    private int taskNumber;

    /** Whether the task is unlocked. */
    private boolean unlocked;

    /** Whether the task is completed. */
    private boolean completed;

    /**
     * Creates a task with a given number and unlock state.
     */
    public TaskProgress(int taskNumber, boolean unlocked) {
        this.taskNumber = taskNumber;
        this.unlocked = unlocked;
        this.completed = false;
    }

    /** Unlocks the task. */
    public void unlock() {
        this.unlocked = true;
    }

    /** Marks the task as completed. */
    public void complete() {
        this.completed = true;
    }
}