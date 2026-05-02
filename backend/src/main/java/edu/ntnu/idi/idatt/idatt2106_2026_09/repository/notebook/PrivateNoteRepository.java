package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.notebook;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.StopPointProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.notebook.PrivateNote;

/**
 * Repository for student private notes.
 * It is used to fetch and store a student's personal notes/reflections.
 */
@Repository
public interface PrivateNoteRepository extends JpaRepository<PrivateNote, UUID> {

    /**
     * Finds all private notes for the given user, ordered by stop id.
     * @param user the id of the student/user
     * @return all private notes for the user
     */
    List<PrivateNote> findByUserOrderByStopPointProgressAsc(User user);

    /**
     * Finds the private note(s) for the given user and stop.
     * @param user the id of the student/user
     * @param stopPointProgress the id of the stop
     * @return the matching private note if it exists
     */
    List<PrivateNote> findAllByUserAndStopPointProgress(
            User user,
            StopPointProgress stopPointProgress
    );


    /**
     * Finds the private note for the given user and stop.
     * @param user the id of the student/user
     * @param stopPointProgress the id of the stop
     * @return the matching private note if it exists
     */
    Optional<PrivateNote> findByUserAndStopPointProgress(
            User user,
            StopPointProgress stopPointProgress);

    /**
     * Finds a private note by id that belongs to the given user.
     * Used for ownership-safe update and delete operations.
     * @param id the note id
     * @param user the owning user
     * @return the note if it exists and belongs to the user
     */
    Optional<PrivateNote> findByIdAndUser(UUID id, User user);

}
