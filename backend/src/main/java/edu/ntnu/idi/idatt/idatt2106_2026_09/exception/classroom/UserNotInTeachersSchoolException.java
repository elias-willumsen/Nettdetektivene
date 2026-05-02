package edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom;

/**
 * Thrown when a user being added to a classroom does not belong to the acting teacher's school.
 */
public class UserNotInTeachersSchoolException extends RuntimeException {

    /**
     * Constructs the exception for the given username and school name.
     *
     * @param username   the username of the user not in the school
     * @param schoolName the name of the teacher's school
     */
    public UserNotInTeachersSchoolException(String username, String schoolName) {
        super("User '" + username + "' does not belong to school '" + schoolName + "'.");
    }
}
