package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.unlockedStop.StopPointStripped;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StopPointRepository extends JpaRepository<StopPointStripped, UUID> {
  List<StopPointStripped> findAllByOrderBySortOrderAsc();
}
