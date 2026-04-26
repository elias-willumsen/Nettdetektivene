package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.TaskProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TaskProgressRepository extends JpaRepository<TaskProgress, UUID> {

    List<TaskProgress> findByStopPointProgress_GameSession_UserAndCompletedTrue(User user);
}
