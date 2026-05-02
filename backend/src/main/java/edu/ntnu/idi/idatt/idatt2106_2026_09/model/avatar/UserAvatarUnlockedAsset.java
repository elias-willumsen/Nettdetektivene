package edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Asset inventory row for a user.
 */
@Entity
@Table(name = "user_avatar_unlocked_assets")
@Getter
@Setter
@NoArgsConstructor
public class UserAvatarUnlockedAsset {

    /** The unique identifier of a user avatar unlocked asset. */
    @EmbeddedId
    private UserAvatarUnlockedAssetId id = new UserAvatarUnlockedAssetId();

    /** The user who owns the asset. */
    @MapsId("username")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "username", nullable = false)
    private User user;

    /** The asset. */
    @MapsId("assetId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private AvatarAsset asset;

    /**
     * Sets the owning user and keeps the embedded ID in sync.
     *
     * @param user owning user
     */
    public void setUser(User user) {
        this.user = user;
        if (user != null) {
            this.id.setUsername(user.getUsername());
        }
    }

    /**
     * Sets the unlocked asset and keeps the embedded ID in sync.
     *
     * @param asset unlocked asset
     */
    public void setAsset(AvatarAsset asset) {
        this.asset = asset;
        if (asset != null) {
            this.id.setAssetId(asset.getId());
        }
    }
}