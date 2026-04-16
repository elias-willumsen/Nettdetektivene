package edu.ntnu.idi.idatt.idatt2106_2026_09.game.model;

import java.util.ArrayList;
import java.util.List;

public class StopPointProgress {
    private final String name;
    private boolean unlocked;
    private boolean completed;
    private final List<TaskProgress> tasks;

    public StopPointProgress(String name, boolean unlocked) {
        this.name = name;
        this.unlocked = unlocked;
        this.completed = false;
        this.tasks = new ArrayList<>();

        this.tasks.add(new TaskProgress(1, true));
        this.tasks.add(new TaskProgress(2, false));
        this.tasks.add(new TaskProgress(3, false));
    }

    public String getName() {
        return name;
    }

    public boolean isUnlocked() {
        return unlocked;
    }

    public boolean isCompleted() {
        return completed;
    }

    public List<TaskProgress> getTasks() {
        return tasks;
    }

    public void unlock() {
        this.unlocked = true;
    }

    public void complete() {
        this.completed = true;
    }
}