package edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom;

import java.util.UUID;

/**
 * Thrown when a user is added to a classroom they already belong to.
 */
public class UserAlreadyInClassroomException extends RuntimeException {
    public UserAlreadyInClassroomException(String username, UUID classroomId) {
        super("User '" + username + "' is already a member of classroom " + classroomId);
    }
}
