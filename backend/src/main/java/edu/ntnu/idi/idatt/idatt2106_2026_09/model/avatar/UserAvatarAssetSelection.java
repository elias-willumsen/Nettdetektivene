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

    @EmbeddedId
    private UserAvatarAssetSelectionId id = new UserAvatarAssetSelectionId();

    @MapsId("avatarId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "avatar_id", nullable = false)
    private UserAvatar avatar;

    @MapsId("assetTypeId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asset_type_id", nullable = false)
    private AvatarAssetType assetType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private AvatarAsset asset;

    public void setAvatar(UserAvatar avatar) {
        this.avatar = avatar;
        if (avatar != null) {
            this.id.setAvatarId(avatar.getId());
        }
    }

    public void setAssetType(AvatarAssetType assetType) {
        this.assetType = assetType;
        if (assetType != null) {
            this.id.setAssetTypeId(assetType.getId());
        }
    }
}