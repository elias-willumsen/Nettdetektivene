package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.StopPointProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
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

    /**
     * Finds all unlocked stop point progress entries for a user, ordered by sequence number.
     *
     * @param user the user whose unlocked stops to return
     * @return unlocked stops in ascending sequence order
     */
    List<StopPointProgress> findByGameSession_UserAndUnlockedTrueOrderBySequenceNumberAsc(User user);

    /**
     * Fetches a stop point progress together with its game session and owning user in one query,
     * avoiding lazy-loading issues when notebook validation accesses {@code gameSession.user}.
     *
     * @param id the stop point progress ID
     * @return the matching stop with game session and user eagerly loaded, or empty if not found
     */
    @EntityGraph(attributePaths = {"gameSession", "gameSession.user"})
    @Query("select s from StopPointProgress s where s.id = :id")
    Optional<StopPointProgress> findByIdWithGameSession(@Param("id") UUID id);
}
