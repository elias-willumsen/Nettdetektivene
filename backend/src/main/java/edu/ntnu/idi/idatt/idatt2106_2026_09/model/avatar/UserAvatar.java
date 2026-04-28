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

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "username", nullable = false, unique = true)
    private User user;

    @Column(name = "gender", nullable = false, length = 20)
    private String gender = "Jente";

    @Column(name = "skin_color", nullable = false, length = 20)
    private String skinColor = "#f6d347";

    @Column(name = "hair_color", nullable = false, length = 20)
    private String hairColor = "#3d2900";

    @Column(name = "eye_color", nullable = false, length = 20)
    private String eyeColor = "#29c4dc";

    @Column(name = "clothing_color", nullable = false, length = 20)
    private String clothingColor = "#5d55d2";

    @Column(name = "display_name", nullable = false, length = 100)
    private String displayName;
}