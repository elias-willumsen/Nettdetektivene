package edu.ntnu.idi.idatt.idatt2106_2026_09.model.game;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/**
 * Represents the progress of a single task within a stop point.
 */
@Entity
@Table(name = "task_progress")
@Getter
@Setter
@NoArgsConstructor
public class TaskProgress {

    /** The unique identifier of a task progress. */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "task_progress_id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
    private UUID id;

    /** The task number (1-based index). */
    @Column(name = "task_number", nullable = false)
    private int taskNumber;

    /** Whether the task is unlocked. */
    @Column(nullable = false)
    private boolean unlocked;

    /** Whether the task is completed. */
    @Column(nullable = false)
    private boolean completed;

    /** Owning stop point. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stop_point_progress_id", nullable = false)
    private StopPointProgress stopPointProgress;

    /**
     * Creates a task with a given number and unlock state.
     *
     * @param taskNumber the task number
     * @param unlocked whether the task starts unlocked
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
