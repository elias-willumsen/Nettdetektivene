package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.avatar;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar.AvatarAsset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for avatar assets.
 */
@Repository
public interface AvatarAssetRepository extends JpaRepository<AvatarAsset, UUID> {

    List<AvatarAsset> findAllByAssetType_TypeNameIgnoreCaseAndActiveTrueOrderBySortOrderAscAssetNameAsc(
            String typeName
    );

    Optional<AvatarAsset> findByAssetKeyIgnoreCaseAndAssetType_TypeNameIgnoreCaseAndActiveTrue(
            String assetKey,
            String typeName
    );
}