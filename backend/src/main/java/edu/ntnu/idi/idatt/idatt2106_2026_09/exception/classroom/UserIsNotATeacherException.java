package edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom;

/**
 * Thrown when a user without the TEACHER role is added as a co-teacher in a classroom.
 */
public class UserIsNotATeacherException extends RuntimeException {

    /**
     * Constructs the exception for the given username.
     *
     * @param username the username of the user that lacks the TEACHER role
     */
    public UserIsNotATeacherException(String username) {
        super("User '" + username + "' does not have the TEACHER role and cannot be added as a co-teacher.");
    }
}
