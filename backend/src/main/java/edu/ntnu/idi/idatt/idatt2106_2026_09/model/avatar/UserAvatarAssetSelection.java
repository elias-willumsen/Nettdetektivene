package edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Equipped asset for a given avatar and asset type.
 */
@Entity
@Table(name = "user_avatar_asset_selection")
@Getter
@Setter
@NoArgsConstructor
public class UserAvatarAssetSelection {

    /** The unique identifier of a user avatar asset selection. */
    @EmbeddedId
    private UserAvatarAssetSelectionId id = new UserAvatarAssetSelectionId();

    /** The equipped avatar. */
    @MapsId("avatarId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "avatar_id", nullable = false)
    private UserAvatar avatar;

    /** The equipped asset type. */
    @MapsId("assetTypeId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asset_type_id", nullable = false)
    private AvatarAssetType assetType;

    /** The equipped asset. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private AvatarAsset asset;

    /** Constructor with avatar and asset type. */
    public void setAvatar(UserAvatar avatar) {
        this.avatar = avatar;
        if (avatar != null) {
            this.id.setAvatarId(avatar.getId());
        }
    }

    /** Constructor with avatar and asset type. */
    public void setAssetType(AvatarAssetType assetType) {
        this.assetType = assetType;
        if (assetType != null) {
            this.id.setAssetTypeId(assetType.getId());
        }
    }
}