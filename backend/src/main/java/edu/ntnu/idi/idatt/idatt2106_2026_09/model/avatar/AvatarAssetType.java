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
 * Asset type such as body, eyes, or object.
 */
@Entity
@Table(name = "avatar_asset_types")
@Getter
@Setter
@NoArgsConstructor
public class AvatarAssetType {

    /** The unique identifier of an asset type. */
    @Id
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
    private UUID id;

    /** The name of the asset type. */
    @Column(name = "type_name", nullable = false, unique = true, length = ValidationConstants.AVATAR_TYPE_NAME_MAX)
    private String typeName;

    /** Timestamp of the creation. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
