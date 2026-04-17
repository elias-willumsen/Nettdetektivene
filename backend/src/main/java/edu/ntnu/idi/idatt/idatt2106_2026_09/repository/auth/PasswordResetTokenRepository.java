package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.auth.PasswordResetToken;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for password reset token persistence operations.
 */
@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, UUID> {

    /**
     * Returns an active, unused password reset token for the given user.
     *
     * @param id token identifier
     * @param user token owner
     * @param now lower bound for token expiration
     * @return matching active token if found
     */
    @EntityGraph(attributePaths = {"user", "user.organization"})
    Optional<PasswordResetToken> findByIdAndUserAndUsedFalseAndExpiresAtAfter(
            UUID id,
            User user,
            LocalDateTime now
    );

    /**
     * Returns all active, unused, non-expired password reset tokens for a user.
     *
     * @param user token owner
     * @param now lower bound for token expiration
     * @return active tokens for the user
     */
    @EntityGraph(attributePaths = {"user", "user.organization"})
    List<PasswordResetToken> findAllByUserAndUsedFalseAndExpiresAtAfter(
            User user,
            LocalDateTime now
    );

    /**
     * Deletes all password reset tokens that belong to the given user.
     *
     * @param user token owner
     */
    void deleteAllByUser(User user);
}
