package edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom;

import java.util.UUID;

/**
 * Thrown when a teacher attempts to leave a classroom but is the only teacher remaining.
 * At least one teacher must remain in every classroom at all times.
 */
public class LastTeacherException extends RuntimeException {
    public LastTeacherException(UUID classroomId) {
        super("Cannot leave classroom " + classroomId
                + ": you are the only teacher. Add another teacher before leaving or delete the classroom instead.");
    }
}
