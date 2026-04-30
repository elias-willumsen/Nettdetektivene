package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.GameSession;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface GameSessionRepository extends JpaRepository<GameSession, UUID> {

    /**
     * Finds a game session by its user username.
     * @param username user username
     * @return optional game session
     */
    @EntityGraph(attributePaths = {"stopPoints"})
    Optional<GameSession> findByUserUsername(String username);

    /**
     * Finds a game session by its identifier.
     * @param id must not be {@literal null}.
     * @return the game session with the given identifier or {@literal Optional#empty()} if none found.
     */
    @Override
    @EntityGraph(attributePaths = {"stopPoints"})
    Optional<GameSession> findById(UUID id);
}