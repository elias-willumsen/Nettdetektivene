package edu.ntnu.idi.idatt.idatt2106_2026_09.model.management;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.GameSession;
import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.ValidationConstants;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * JPA entity representing a user account.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    /** Unique username used for login and primary key. */
    @Id
    @NotBlank
    @Size(max = ValidationConstants.USERNAME_MAX)
    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    /** User's hashed password */
    @NotBlank
    @Size(max = 255)
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    /** User's first name. */
    @NotBlank
    @Size(max = ValidationConstants.GEN_NAME_MAX)
    @Column(name = "first_name", nullable = false, length = 130)
    private String firstName;

    /** User's last name. */
    @NotBlank
    @Size(max = ValidationConstants.GEN_NAME_MAX)
    @Column(name = "last_name", nullable = false, length = 130)
    private String lastName;

    /** Role stored as string
     * -- SETTER --
     *  Assigns the fixed backend role directly.
     *
     * @param role fixed system role
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "user_role", nullable = false, length = 20)
    private SystemRole role;

    /** Immutable owning school for the user account. */
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "school_id", nullable = false, updatable = false)
    private School school;

    /** Current score. */
    @Column(name = "score", nullable = false)
    private int score = 0;

    /** Number of repeated questions. */
    @Column(name = "question_repeats", nullable = false)
    private int questionRepeats = 0;

    /** Timestamp for when the user was created. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Timestamp for the most recent update to the user record. */

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /** Flag indicating whether the user account is enabled. */
    @Column(name = "active", nullable = false)
    private boolean active = true;

    /** Timestamp for the user's most recent successful login. */
    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    /** The user's active game session, if any. */
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private GameSession activeGameSession;


    /** Schools the user belongs to. */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_school_connector",
            joinColumns = @JoinColumn(name = "username"),
            inverseJoinColumns = @JoinColumn(name = "school_id")
    )
    private Set<School> schools = new LinkedHashSet<>();

    /** Initializes creation timestamp before first persist. */
    @PrePersist
    private void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        if (this.createdAt == null) {
            this.createdAt = now;
        }
        if (this.lastLoginAt == null) {
            this.lastLoginAt = now;
        }
        this.updatedAt = now;
    }

    /** Refreshes the update timestamp before the entity is modified. */
    @PreUpdate
    private void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Sets the active game session and keeps the bidirectional relation in sync.
     *
     * @param activeGameSession the active session
     */
    public void setActiveGameSession(GameSession activeGameSession) {
        this.activeGameSession = activeGameSession;
        if (activeGameSession != null && activeGameSession.getUser() != this) {
            activeGameSession.setUser(this);
        }
    }
}
