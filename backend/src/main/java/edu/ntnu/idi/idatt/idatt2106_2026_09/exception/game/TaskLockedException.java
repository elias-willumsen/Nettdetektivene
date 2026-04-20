package edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a student attempts to submit an answer for a task that is still locked.
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class TaskLockedException extends RuntimeException {

    public TaskLockedException(int taskNumber) {
        super("Task " + taskNumber + " is locked. Complete the previous task first.");
    }
}