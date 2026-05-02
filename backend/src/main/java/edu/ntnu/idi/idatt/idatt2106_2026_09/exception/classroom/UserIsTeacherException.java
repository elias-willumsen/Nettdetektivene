package edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom;

/**
 * Thrown when a user with the TEACHER role is added as a pupil in a classroom.
 */
public class UserIsTeacherException extends RuntimeException {

    /**
     * Constructs the exception for the given username.
     *
     * @param username the username of the user that has the TEACHER role
     */
    public UserIsTeacherException(String username) {
        super("User '" + username + "' has the TEACHER role and cannot be added as a pupil.");
    }
}
