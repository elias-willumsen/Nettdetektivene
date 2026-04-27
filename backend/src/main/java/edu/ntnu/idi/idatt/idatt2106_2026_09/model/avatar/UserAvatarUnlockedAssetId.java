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
 * Composite key for unlocked avatar assets.
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class UserAvatarUnlockedAssetId implements Serializable {

    @Column(name = "username", nullable = false, length = 31)
    private String username;

    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "asset_id", nullable = false, columnDefinition = "BINARY(16)")
    private UUID assetId;
}