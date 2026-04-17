package edu.ntnu.idi.idatt.idatt2106_2026_09.model.game;

import java.util.UUID;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single game session for a player.
 * 
 * A GameSession tracks the overall progress of the player,
 * including the current game status and progression through stop points.
 */
public class GameSession {
    private final UUID id;
    private GameStatus status;
    private final List <StopPointProgress> stopPoints;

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
     * Returns the unique ID of the session.
     *
     * @return session ID
     */
    public UUID getId() {
        return id;
    }

    /**
     * Returns the current game status.
     *
     * @return current GameStatus
     */
    public GameStatus getStatus() {
        return status;
    }

    /**
     * Returns the list of stop points in the session
     * 
     * @return list of StopPointProgress
     */
    public List<StopPointProgress> getStopPoints() {
        return stopPoints;
    }

    /**
     * Starts the game by setting status to IN_PROGRESS.
     */
    public void start() {
        this.status = GameStatus.IN_PROGRESS;
    }

    /**
     * Marks the game as completed.
     */
    public void complete() {
        this.status = GameStatus.COMPLETED;
    }
}
