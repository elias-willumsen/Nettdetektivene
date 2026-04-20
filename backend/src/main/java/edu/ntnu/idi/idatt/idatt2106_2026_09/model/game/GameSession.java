package edu.ntnu.idi.idatt.idatt2106_2026_09.model.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.GameStatus;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents a single game session for a player.
 * A GameSession tracks the overall progress of the player,
 * including the current game status and progression through stop points.
 */
@Getter
@Setter
public class GameSession {

    /** The unique ID of the session. */
    private UUID id;

    /** The current game status. */
    private GameStatus status;

    /** The stop points in the session. */
    private List<StopPointProgress> stopPoints = new ArrayList<>();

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
}