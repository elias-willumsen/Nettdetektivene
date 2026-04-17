package edu.ntnu.idi.idatt.idatt2106_2026_09.model.game;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * Represents the progress of a single task within a stop point.
 */
@Entity
@Table(
        name = "task_progess"
        //,
        //uniqueConstraints = @UniqueConstraint(name = "", columnNames = {"", ""})
)
@Getter
@Setter
@NoArgsConstructor
public class TaskProgress {

    /** The id of the task progress*/
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** Returns the task number. */
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int taskNumber;

    /**  Returns whether the task is unlocked. */
    @Column(nullable = false)
    private boolean unlocked;

    /**  Returns whether the task is completed. */
    @Column(nullable = false)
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