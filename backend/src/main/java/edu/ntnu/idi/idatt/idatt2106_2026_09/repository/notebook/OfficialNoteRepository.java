package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.notebook;

import java.util.List;
import java.util.UUID;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.StopPointProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.TaskProgress;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.notebook.OfficialNote;

/**
 * Repository for official notes.
 * It is used to fetch premade notes that have been unlocked for a specific student.
 */
@Repository
public interface OfficialNoteRepository extends JpaRepository<OfficialNote, UUID> {

    /**
     * Finds all unlocked official notes for a specific user.
     * 
     * Join path:
     * unlocked_notes -> official_notes -> levels -> path_stops
     * 
     * @param taskProgresses the task progress of the student/user
     * @return a list of unlocked official notes with related level and stop data
     */

    @EntityGraph(attributePaths = {
            "taskProgress",
            "taskProgress.stopPointProgress"
    })
    @Query("""
    select o
    from OfficialNote o
    where o.taskProgress in :taskProgresses
    order by o.taskProgress.id, o.sortOrder
""")
    List<OfficialNote> findByTaskProgresses(
            @Param("taskProgresses") List<TaskProgress> taskProgresses
    );
}
