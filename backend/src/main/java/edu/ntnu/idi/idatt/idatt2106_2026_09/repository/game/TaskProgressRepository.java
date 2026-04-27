package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game;


import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.TaskProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for task progress.
 */
@Repository
public interface TaskProgressRepository extends JpaRepository<TaskProgress, UUID> {

    /**
     * Finds all private notes based on completed task progress for a user.
     * @param user the user to find progress for
     * @return all completed task progress for the user
     */
    List<TaskProgress> findByStopPointProgress_GameSession_UserAndCompletedTrue(User user);}
