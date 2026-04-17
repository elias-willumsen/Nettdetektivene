package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.auth.RefreshToken;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Repository for refresh token persistence operations.
 * Provides query methods used by hashed token rotation, revocation,
 * and user-scoped session management workflows.
 */
@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    /**
     * Returns all active non-revoked refresh tokens for a user.
     *
     * @param user owner of the refresh tokens
     * @return active refresh tokens for the user
     */
    @EntityGraph(attributePaths = {"user", "user.organization"})
    List<RefreshToken> findAllByUserAndRevokedFalse(User user);

    /**
     * Returns all active non-revoked and non-expired refresh tokens for a user.
     *
     * @param user owner of the refresh tokens
     * @param now lower bound for token expiration
     * @return active refresh tokens for the user that have not yet expired
     */
    @EntityGraph(attributePaths = {"user", "user.organization"})
    List<RefreshToken> findAllByUserAndRevokedFalseAndExpiresAtAfter(
            User user,
            LocalDateTime now
    );

    /**
     * Returns all non-revoked and non-expired refresh tokens.
     *
     * @param now lower bound for token expiration
     * @return all non-revoked refresh tokens that have not yet expired
     */
    @EntityGraph(attributePaths = {"user", "user.organization"})
    List<RefreshToken> findAllByRevokedFalseAndExpiresAtAfter(
            LocalDateTime now
    );

    /**
     * Returns a single active refresh token by its selector identifier.
     *
     * @param id refresh token selector identifier
     * @param now lower bound for token expiration
     * @return matching active refresh token if found
     */
    @EntityGraph(attributePaths = {"user", "user.organization"})
    java.util.Optional<RefreshToken> findByIdAndRevokedFalseAndExpiresAtAfter(
            UUID id,
            LocalDateTime now
    );

    /**
     * Returns all active non-revoked and non-expired refresh tokens for a user ordered by newest first.
     *
     * @param user owner of the refresh tokens
     * @param now lower bound for token expiration
     * @return active refresh tokens for the user ordered by creation time descending
     */
    @EntityGraph(attributePaths = {"user", "user.organization"})
    List<RefreshToken> findAllByUserAndRevokedFalseAndExpiresAtAfterOrderByCreatedAtDesc(
            User user,
            LocalDateTime now
    );

    /**
     * Returns all refresh tokens that expired before the given timestamp.
     *
     * @param now upper bound for token expiration
     * @return expired refresh tokens
     */
    List<RefreshToken> findAllByExpiresAtBefore(LocalDateTime now);

    /**
     * Deletes all refresh tokens that belong to the given user.
     *
     * @param user owner of the refresh tokens
     */
    void deleteAllByUser(User user);
}
