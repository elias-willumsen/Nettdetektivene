package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.unlockedStop.CompletedStopId;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.unlockedStop.CompletedStopPointStripped;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompletedStopRepository extends JpaRepository<CompletedStopPointStripped, CompletedStopId> {

  List<CompletedStopPointStripped> findByIdUsername(String username);
}