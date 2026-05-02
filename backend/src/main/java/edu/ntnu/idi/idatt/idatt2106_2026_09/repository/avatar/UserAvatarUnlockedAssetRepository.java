package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.avatar;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar.UserAvatarUnlockedAsset;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar.UserAvatarUnlockedAssetId;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository for unlocked avatar assets per user.
 */
@Repository
public interface UserAvatarUnlockedAssetRepository
        extends JpaRepository<UserAvatarUnlockedAsset, UserAvatarUnlockedAssetId> {

    /**
     * Checks if a user has unlocked an asset.
     * @param username username of the user
     * @param assetId identifier of the asset
     * @return true if the user has unlocked the asset
     */
    boolean existsByUserUsernameAndAssetId(String username, UUID assetId);

    /**
     * Finds all asset ids of an asset type that a user has unlocked.
     * @param username username of the user
     * @param typeName type name of the asset
     * @return set of asset identifiers
     */
    @Query("""
            select unlocked.asset.id
            from UserAvatarUnlockedAsset unlocked
            where unlocked.user.username = :username
              and lower(unlocked.asset.assetType.typeName) = lower(:typeName)
            """)
    Set<UUID> findUnlockedAssetIdsByUsernameAndTypeName(
            @Param("username") String username,
            @Param("typeName") String typeName
    );
}