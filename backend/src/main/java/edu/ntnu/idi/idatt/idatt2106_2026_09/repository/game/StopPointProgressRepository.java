package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.StopPointProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for stop point progress.
 */
@Repository
public interface StopPointProgressRepository extends JpaRepository<StopPointProgress, UUID> {

    /**
     * Finds all official notes for completed stop point progress for a user.
     * @param user the user to find progress for
     * @return all completed stop point progress for the user
     */
    List<StopPointProgress> findByGameSession_UserAndCompletedTrue(User user);
}
