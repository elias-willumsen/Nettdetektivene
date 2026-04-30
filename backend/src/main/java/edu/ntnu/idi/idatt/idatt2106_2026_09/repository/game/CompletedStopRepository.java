package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.unlockedStop.CompletedStop;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.unlockedStop.CompletedStopPointStripped;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for completed stops for persistance
 */
public interface CompletedStopRepository extends JpaRepository<CompletedStopPointStripped, CompletedStop> {

  /**
   * findByUsername gives a list of the stop points the user has unlocked.
   *
   * @param username String containing username.
   * @return List of unlocked stop points
   */
  List<CompletedStopPointStripped> findByIdUsername(String username);
}