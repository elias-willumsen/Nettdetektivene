package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.notebook;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.notebook.OfficialNote;

/**
 * Repository for official notes.
 * 
 * It is used to fetch premade notes that have been unlocked for a specific student.
 */
@Repository
public interface OfficialNoteRepository extends JpaRepository<OfficialNote, Integer> {

    /**
     * Finds all unlocked official notes for a specific user.
     * 
     * Join path:
     * unlocked_notes -> official_notes -> levels -> path_stops
     * 
     * @param userId the id of the student/user
     * @return a list of unlocked official notes with related level and stop data
     */
    @Query(value = """
        SELECT
            o.id AS id,
            o.level_id AS levelId,
            s.id AS stopId,
            s.title AS stopTitle,
            s.title AS title,
            o.content AS content
        FROM unlocked_notes u
        JOIN official_notes o ON u.note_id = o.id
        JOIN levels l ON o.level_id = l.id
        JOIN path_stops s ON l.stop_id = s.id
        WHERE u.user_id = :userId
        ORDER BY s.sort_order, l.sort_order, o.sort_order
        """, nativeQuery = true)
    List<OfficialNoteProjection> findUnlockedOfficialNotesByUserId(@Param("userId") Integer userId);

}
