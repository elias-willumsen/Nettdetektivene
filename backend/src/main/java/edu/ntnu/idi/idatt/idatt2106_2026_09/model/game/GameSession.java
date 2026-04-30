package edu.ntnu.idi.idatt.idatt2106_2026_09.model.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.GameStatus;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents a single active game session for a user.
 * A GameSession tracks the overall progress of the player,
 * including the current game status and progression through stop points.
 */
@Entity
@Table(name = "game_session")
@Getter
@Setter
public class GameSession {

    /** The unique ID of the session. */
    @Id
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "game_session_id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
    private UUID id;

    /** The current game status. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private GameStatus status;

    /** The user that owns this active session. */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "username", unique = true)
    private User user;

    /** The stop points belonging to this game session. */
    @OneToMany(mappedBy = "gameSession", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sequenceNumber ASC")
    private List<StopPointProgress> stopPoints = new ArrayList<>();

    /** Timestamp for when the session record was first created. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Timestamp for the most recent update to the session record. */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Creates a new game session with default stop points.
     */
    public GameSession() {
        this.id = UUID.randomUUID();
        this.status = GameStatus.NOT_STARTED;
        this.stopPoints = new ArrayList<>();

        addStopPoint(new StopPointProgress(1, "Nyhetskvartalet", true,3));
        addStopPoint(new StopPointProgress(2, "Fotografen", false,3));
        addStopPoint(new StopPointProgress(3, "Postkontoret", false,3));
        addStopPoint(new StopPointProgress(4, "Datasenteret", false, 5));
    }

    /**
     * Creates a new game session for a user with default stop points.
     *
     * @param user owner of the session
     */
    public GameSession(User user) {
        this();
        this.user = user;
    }

    /**
     * Adds a stop point and keeps the bidirectional relation in sync.
     *
     * @param stopPoint stop point to add
     */
    public void addStopPoint(StopPointProgress stopPoint) {
        stopPoints.add(stopPoint);
        stopPoint.setGameSession(this);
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
        LocalDateTime now = LocalDateTime.now();

        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        if (this.status == null) {
            this.status = GameStatus.NOT_STARTED;
        }
        if (this.createdAt == null) {
            this.createdAt = now;
        }
        this.updatedAt = now;
    }

    /** Refreshes the update timestamp before the entity is modified. */
    @PreUpdate
    private void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Sets the user and keeps the bidirectional relation in sync.
     *
     * @param user owner of the session
     */
    public void setUser(User user) {
        this.user = user;
        if (user != null && user.getActiveGameSession() != this) {
            user.setActiveGameSession(this);
        }
    }
}
