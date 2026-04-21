package edu.ntnu.idi.idatt.idatt2106_2026_09.model.game;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents the progress of a single stop point in the game.
 * A stop point contains multiple tasks that must be completed
 * in order to progress further in the game.
 */
@Entity
@Table(name = "stop_point_progress")
@Getter
@Setter
@NoArgsConstructor
public class StopPointProgress {

    /** The unique identifier of a stop point progress */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** The stop progress name
     * -- GETTER --
     *  Returns the name of the stop point.
     *
     */
    @Column(name = "point_progress_name", nullable = false, length = 50)
    private String name;

    /** The boolean value if a stop point is unlocked or not
     * -- GETTER --
     *  Returns whether the stop point is unlocked.
     *
     */
    @Column(nullable = false)
    private boolean unlocked;

    /** The boolean value if a stop point is completed or not
     * -- GETTER --
     *  Returns whether the stop point is completed.
     *
     */
    @Column(nullable = false)
    private boolean completed;


    /** Returns the list of all tasks in the stop point
     * -- GETTER --
     *  Returns the tasks belonging to this stop point.
     *
     */
    @ElementCollection
    @CollectionTable(
            name = "stop_point_progress_tasks",
            joinColumns = @JoinColumn(name = "stop_point_progress_id")
    )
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