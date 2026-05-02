package edu.ntnu.idi.idatt.idatt2106_2026_09.model.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.ValidationConstants;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents the progress of a single stop point in the game.
 */
@Entity
@Table(name = "stop_point_progress")
@Getter
@Setter
@NoArgsConstructor
public class StopPointProgress {

    /** The unique identifier of a stop point progress. */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "stop_point_progress_id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
    private UUID id;

    /** Order of the stop point within the game session. */
    @Column(name = "sequence_number", nullable = false)
    private int sequenceNumber;

    /** The stop point name. */
    @Column(name = "point_progress_name", nullable = false, length = ValidationConstants.POINT_PROGRESS_NAME_MAX)
    private String name;

    /** Whether the stop point is unlocked.
     * -- SETTER --
     *  Toggles
     *
     * @param unlocked
     */
    @Setter
    @Column(nullable = false)
    private boolean unlocked;

    /** Whether the stop point is completed. */
    @Column(nullable = false)
    private boolean completed;

    /** Owning game session. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_session_id", nullable = false)
    private GameSession gameSession;


    /** Tasks belonging to this stop point. */
    @OneToMany(mappedBy = "stopPointProgress", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("taskNumber ASC")
    private List<TaskProgress> tasks = new ArrayList<>();

    /**
     * Creats a stop point with 3 tasks by default.
     * @param sequenceNumber order within the session
     * @param name name of the stop point
     * @param unlocked whether the stop point is initially unlocked
     */
    public StopPointProgress(int sequenceNumber, String name, boolean unlocked) {
        this(sequenceNumber, name, unlocked, 3);
    }

    /**
     * Creates a stop point with a custom number of tasks.
     *
     * @param sequenceNumber order within the session
     * @param name name of the stop point
     * @param unlocked whether the stop point is initially unlocked
     * @param taskCount number of tasks in this stop point
     */
    public StopPointProgress(int sequenceNumber, String name, boolean unlocked, int taskCount) {
        this.sequenceNumber = sequenceNumber;
        this.name = name;
        this.unlocked = unlocked;
        this.completed = false;

        for (int i = 1; i <= taskCount; i++) {
            addTask(new TaskProgress(i, i == 1));
        }
    }

    /**
     * Adds a task and keeps the bidirectional relation in sync.
     *
     * @param task task to add
     */
    public void addTask(TaskProgress task) {
        tasks.add(task);
        task.setStopPointProgress(this);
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
