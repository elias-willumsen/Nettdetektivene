package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.GameSession;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface GameSessionRepository extends JpaRepository<GameSession, UUID> {

    @EntityGraph(attributePaths = {"stopPoints"})
    Optional<GameSession> findByUserUsername(String username);

    @Override
    @EntityGraph(attributePaths = {"stopPoints"})
    Optional<GameSession> findById(UUID id);
}