package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.auth.RecoveryKey;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for recovery key persistence operations.
 * Provides query methods used by password recovery verification,
 * lifecycle management, and user-scoped recovery key administration.
 */
@Repository
public interface RecoveryKeyRepository extends JpaRepository<RecoveryKey, UUID> {

    /**
     * Finds an unused recovery key by owning user and hashed key value.
     *
     * @param user owner of the recovery key
     * @param keyHash hashed recovery key value
     * @return the matching unused recovery key if found
     */
    Optional<RecoveryKey> findByUserAndKeyHashAndUsedFalse(
            User user,
            String keyHash
    );

    /**
     * Returns all recovery keys that belong to the given user.
     *
     * @param user owner of the recovery keys
     * @return all recovery keys associated with the user
     */
    List<RecoveryKey> findAllByUser(
            User user
    );

    /**
     * Returns all unused recovery keys that belong to the given user.
     *
     * @param user owner of the recovery keys
     * @return all unused recovery keys associated with the user
     */
    List<RecoveryKey> findAllByUserAndUsedFalse(
            User user
    );

    /**
     * Counts unused recovery keys for the given user.
     *
     * @param user owner of the recovery keys
     * @return number of recovery keys that have not been used
     */
    long countByUserAndUsedFalse(
            User user
    );

    /**
     * Deletes all recovery keys that belong to the given user.
     *
     * @param user owner of the recovery keys
     */
    void deleteAllByUser(
            User user
    );

    /**
     * Finds a recovery key by identifier within the scope of a specific user.
     *
     * @param recoveryKeyId recovery key identifier
     * @param user owner of the recovery key
     * @return the matching recovery key if found
     */
    Optional<RecoveryKey> findByIdAndUser(
            UUID recoveryKeyId,
            User user
    );
}
