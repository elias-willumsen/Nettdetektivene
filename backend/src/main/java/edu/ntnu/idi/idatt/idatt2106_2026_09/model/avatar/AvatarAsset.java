package edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar;

import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.ValidationConstants;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Asset definition that can be equipped on an avatar.
 */
@Entity
@Table(name = "avatar_assets")
@Getter
@Setter
@NoArgsConstructor
public class AvatarAsset {

    /** The unique identifier of an asset. */
    @Id
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
    private UUID id;

    /** The type of asset. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asset_type_id", nullable = false)
    private AvatarAssetType assetType;

    /** The unique key of the asset. */
    @Column(name = "asset_key", nullable = false, unique = true, length = 100)
    private String assetKey;

    /** The name of the asset. */
    @Column(name = "asset_name", length = ValidationConstants.ASSET_NAME_MAX)
    private String assetName;

    /** The URL of the asset. */
    @Column(name = "asset_url", length = ValidationConstants.ASSET_URL_MAX)
    private String assetUrl;

    /** Whether the asset is active. */
    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    /** The sort order of the asset. */
    @Column(name = "sort_order", nullable = false)
    private int sortOrder = 0;

    /** Timestamp for when the asset was created. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}