package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.avatar;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar.UserAvatar;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for user avatar roots.
 */
@Repository
public interface UserAvatarRepository extends JpaRepository<UserAvatar, UUID> {

    /**
     * Finds an avatar by its user username.
     * @param username user username
     * @return optional avatar
     */
    Optional<UserAvatar> findByUserUsername(String username);
}