package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.avatar;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar.UserAvatarAssetSelection;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar.UserAvatarAssetSelectionId;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for equipped avatar selections.
 */
@Repository
public interface UserAvatarAssetSelectionRepository
        extends JpaRepository<UserAvatarAssetSelection, UserAvatarAssetSelectionId> {

    @EntityGraph(attributePaths = {"asset", "assetType"})
    Optional<UserAvatarAssetSelection> findByAvatar_IdAndAssetType_TypeNameIgnoreCase(
            java.util.UUID avatarId,
            String typeName
    );

    void deleteByAvatar_IdAndAssetType_TypeNameIgnoreCase(
            java.util.UUID avatarId,
            String typeName
    );
}