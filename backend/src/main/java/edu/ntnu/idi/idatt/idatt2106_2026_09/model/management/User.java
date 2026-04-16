package edu.ntnu.idi.idatt.idatt2106_2026_09.model.management;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA entity representing an employee account within the system.
 * Stores user identity.
 */
@Entity
@Table(
        name = "users",
        uniqueConstraints = @UniqueConstraint(name = "", columnNames = {"", ""})
)
@Getter
@Setter
@NoArgsConstructor
public class User {

    /** User's username  as primary key  */
    @Id
    @NotBlank
    @Size(max = 50)
    @Setter(AccessLevel.NONE)
    @Column(name = "username", nullable = false, updatable = false, length = 50)
    String username;

    /** User's hashed password    */
    @NotBlank
    @Size(max = 255)
    @Column(name = "password_hash", nullable = false, length = 255)
    String passwordHash;

}
