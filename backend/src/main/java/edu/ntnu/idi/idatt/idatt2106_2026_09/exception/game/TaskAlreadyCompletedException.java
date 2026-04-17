package edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a student attempts to submit an answer for a task that is already completed.
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class TaskAlreadyCompletedException extends RuntimeException {

    public TaskAlreadyCompletedException(int taskNumber) {
        super("Task " + taskNumber + " is already completed.");
    }
}