package edu.ntnu.idi.idatt.idatt2106_2026_09.model.management;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Transitional legacy role entity retained for migration and test fixture support.
 */
@Entity
@Table(
        name = "roles",
        uniqueConstraints = @UniqueConstraint(name = "", columnNames = {"", ""})
)
@Getter
@Setter
@NoArgsConstructor
public class Role {

    @Id
    @Column(nullable = false, length = 100)
    private String name;

}
