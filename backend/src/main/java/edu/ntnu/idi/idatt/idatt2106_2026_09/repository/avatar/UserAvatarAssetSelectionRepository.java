package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.avatar;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar.UserAvatarAssetSelection;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar.UserAvatarAssetSelectionId;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for equipped avatar selections.
 */
@Repository
public interface UserAvatarAssetSelectionRepository
        extends JpaRepository<UserAvatarAssetSelection, UserAvatarAssetSelectionId> {

    /**
     * Finds an equipped asset by its avatar ID and asset type name.
     * @param avatarId avatar identifier
     * @param typeName asset type name
     * @return optional equipped asset
     */
    @EntityGraph(attributePaths = {"asset", "assetType"})
    Optional<UserAvatarAssetSelection> findByAvatar_IdAndAssetType_TypeNameIgnoreCase(
            UUID avatarId,
            String typeName
    );

    /**
     * Deletes an equipped asset by its avatar ID and asset type name.
     * @param avatarId avatar identifier
     * @param typeName asset type name
     */
    void deleteByAvatar_IdAndAssetType_TypeNameIgnoreCase(
            UUID avatarId,
            String typeName
    );
}