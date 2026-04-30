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

    /**
     * Finds all active assets of a given type.
     * @param typeName type name
     * @return list of assets
     */
    List<AvatarAsset> findAllByAssetType_TypeNameIgnoreCaseAndActiveTrueOrderBySortOrderAscAssetNameAsc(
            String typeName
    );

    /**
     * Finds an active asset by its key and type.
     * @param assetKey asset key
     * @param typeName type name
     * @return optional asset
     */
    Optional<AvatarAsset> findByAssetKeyIgnoreCaseAndAssetType_TypeNameIgnoreCaseAndActiveTrue(
            String assetKey,
            String typeName
    );
}