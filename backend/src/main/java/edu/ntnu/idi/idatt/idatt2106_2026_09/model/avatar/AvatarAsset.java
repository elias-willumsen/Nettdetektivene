package edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar;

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

    @Id
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asset_type_id", nullable = false)
    private AvatarAssetType assetType;

    @Column(name = "asset_key", nullable = false, unique = true, length = 100)
    private String assetKey;

    @Column(name = "asset_name", length = 100)
    private String assetName;

    @Column(name = "asset_url", length = 255)
    private String assetUrl;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}