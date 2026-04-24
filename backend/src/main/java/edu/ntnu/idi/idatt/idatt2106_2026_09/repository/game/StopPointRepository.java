package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.unlockedStop.StopPointStripped;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StopPointRepository extends JpaRepository<StopPointStripped, Long> {
}