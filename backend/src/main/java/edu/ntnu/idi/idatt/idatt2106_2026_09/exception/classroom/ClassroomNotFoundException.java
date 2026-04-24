package edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom;

import java.util.UUID;

/**
 * Thrown when a classroom cannot be found for the given identifier.
 */
public class ClassroomNotFoundException extends RuntimeException {
    public ClassroomNotFoundException(UUID classroomId) {
        super("Classroom not found: " + classroomId);
    }
}
