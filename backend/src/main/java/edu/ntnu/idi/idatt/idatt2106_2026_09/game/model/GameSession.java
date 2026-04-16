package edu.ntnu.idi.idatt.idatt2106_2026_09.game.model;

import java.util.UUID;
import java.util.ArrayList;
import java.util.List;

public class GameSession {
    private final UUID id;
    private GameStatus status;
    private final List <StopPointProgress> stopPoints;

    public GameSession() {
        this.id = UUID.randomUUID();
        this.status = GameStatus.NOT_STARTED;
        this.stopPoints = new ArrayList<>();
        this.stopPoints.add(new StopPointProgress("Nyhetskvartalet", true));
        this.stopPoints.add(new StopPointProgress("Fotografen", false));
        this.stopPoints.add(new StopPointProgress("Postkontoret", false));
    }

    public UUID getId() {
        return id;
    }

    public GameStatus getStatus() {
        return status;
    }

    public List<StopPointProgress> getStopPoints() {
        return stopPoints;
    }

    public void start() {
        this.status = GameStatus.IN_PROGRESS;
    }

    public void complete() {
        this.status = GameStatus.COMPLETED;
    }
}
