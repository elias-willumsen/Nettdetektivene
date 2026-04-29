package edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Composite key for selected avatar assets.
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class UserAvatarAssetSelectionId implements Serializable {

    /** The unique identifier of the avatar. */
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "avatar_id", nullable = false, columnDefinition = "BINARY(16)")
    private UUID avatarId;

    /** The unique identifier of the asset type. */
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "asset_type_id", nullable = false, columnDefinition = "BINARY(16)")
    private UUID assetTypeId;
}