package edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import jakarta.persistence.*;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Avatar root entity for a single user.
 */
@Entity
@Table(name = "user_avatars")
@Getter
@Setter
@NoArgsConstructor
public class UserAvatar {

    /** The unique identifier of the avatar. */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
    private UUID id;

    /** The user that owns this avatar. */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "username", nullable = false, unique = true)
    private User user;

    /** The avatar's gender. */
    @Column(name = "gender", nullable = false, length = 20)
    private String gender = "Jente";

    /** The avatar's skin color. */
    @Column(name = "skin_color", nullable = false, length = 20)
    private String skinColor = "#f6d347";

    /** The avatar's hair color. */
    @Column(name = "hair_color", nullable = false, length = 20)
    private String hairColor = "#3d2900";

    /** The avatar's eye color. */
    @Column(name = "eye_color", nullable = false, length = 20)
    private String eyeColor = "#29c4dc";

    /** The avatar's clothing color. */
    @Column(name = "clothing_color", nullable = false, length = 20)
    private String clothingColor = "#5d55d2";

    /** The avatar's display name. */
    @Column(name = "display_name", nullable = false, length = 31)
    private String displayName;
}