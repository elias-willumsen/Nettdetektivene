package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.unlockedStop.StopPointStripped;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for all the stop points for persistence.
 */
public interface StopPointRepository extends JpaRepository<StopPointStripped, UUID> {

  /**
   * findAllBySortOrderAsc ensures the query sorts all stops, before further processing.
   * This is what defines the order the stops will appear in the final application.
   *
   * @return List of stop points with title, image and a boolean indicating if a stop is unlocked.
   */
  List<StopPointStripped> findAllByOrderBySortOrderAsc();
}
