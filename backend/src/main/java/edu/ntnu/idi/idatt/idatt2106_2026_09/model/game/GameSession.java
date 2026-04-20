package edu.ntnu.idi.idatt.idatt2106_2026_09.model.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.GameStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single game session for a player.
 * A GameSession tracks the overall progress of the player,
 * including the current game status and progression through stop points.
 */
@Entity
@Table(
        name = "game_session"
        //,
        //uniqueConstraints = @UniqueConstraint(name = "", columnNames = {"", ""})
)
@Getter
@Setter
public class GameSession {
    /** The unique ID of the session. */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "game_session_id", nullable = false, updatable = false)
    private UUID id;

    /** The current game status. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private GameStatus status;

    /** Returns the list of stop points in the session */
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "game_session_id")
    private List<StopPointProgress> stopPoints = new ArrayList<>();

    /** Timestamp for when the user record was first created. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Timestamp for the most recent update to the user record. */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;


    /**
     * Creates a new game session with default stop points.
     * 
     * The session starts in NOT_STARTED state, with only the first
     * stop point unlocked.
     */
    public GameSession() {
        this.id = UUID.randomUUID();
        this.status = GameStatus.NOT_STARTED;
        this.stopPoints = new ArrayList<>();
        this.stopPoints.add(new StopPointProgress("Nyhetskvartalet", true));
        this.stopPoints.add(new StopPointProgress("Fotografen", false));
        this.stopPoints.add(new StopPointProgress("Postkontoret", false));
    }

    /**
     * Starts the game by setting status to IN_PROGRESS.
     */
    public void start() {
        if (status == GameStatus.NOT_STARTED) {
            this.status = GameStatus.IN_PROGRESS;
        }
    }

    /**
     * Marks the game as completed.
     */
    public void complete() {
        this.status = GameStatus.COMPLETED;
    }

    /** Initializes creation and update timestamps before the entity is first persisted. */
    @PrePersist
    private void prePersist() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    /** Refreshes the update timestamp before the entity is modified. */
    @PreUpdate
    private void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
