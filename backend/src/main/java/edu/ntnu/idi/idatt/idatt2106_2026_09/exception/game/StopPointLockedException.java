package edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a student attempts to access a stop point that is still locked.
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class StopPointLockedException extends RuntimeException {

    public StopPointLockedException(int stopPointIndex) {
        super("Stop point " + stopPointIndex + " is locked. Complete the previous stop point first.");
    }
}