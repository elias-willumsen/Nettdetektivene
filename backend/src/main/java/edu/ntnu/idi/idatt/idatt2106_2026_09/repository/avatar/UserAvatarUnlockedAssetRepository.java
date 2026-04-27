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

    boolean existsByUserUsernameAndAssetId(String username, UUID assetId);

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