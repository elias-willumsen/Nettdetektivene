package edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom;

import java.util.UUID;

/**
 * Thrown when a user attempts a teacher-only classroom operation
 * but is not a teacher in that classroom.
 */
public class NotAClassroomTeacherException extends RuntimeException {
    public NotAClassroomTeacherException(String username, UUID classroomId) {
        super("User '" + username + "' is not a teacher in classroom " + classroomId);
    }
}
