package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.avatar;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar.AvatarAssetType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for avatar asset types.
 */
@Repository
public interface AvatarAssetTypeRepository extends JpaRepository<AvatarAssetType, UUID> {

    /**
     * Finds an asset type by its name.
     * @param typeName type name
     * @return optional asset type
     */
    Optional<AvatarAssetType> findByTypeNameIgnoreCase(String typeName);
}