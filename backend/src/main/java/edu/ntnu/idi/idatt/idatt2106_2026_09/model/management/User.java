package edu.ntnu.idi.idatt.idatt2106_2026_09.model.management;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.GameSession;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * JPA entity representing an account within the system.
 * Stores user identity.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    /** User's username as primary key */
    @Id
    @NotBlank
    @Size(max = 50)
    @Setter(AccessLevel.NONE)
    @Column(name = "username", nullable = false, updatable = false, length = 50)
    private String username;

    /** User's hashed password */
    @NotBlank
    @Size(max = 255)
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    /** Fixed authorization role granted to the user. */
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 32)
    private SystemRole role;

    /** Timestamp for when the user record was first created. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Timestamp for the most recent update to the user record. */
    @Column(name = "updated_at")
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

    /** Initializes creation and update timestamps before the entity is first persisted. */
    @PrePersist
    private void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    /** Refreshes the update timestamp before the entity is modified. */
    @PreUpdate
    private void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Assigns the fixed backend role directly.
     *
     * @param role fixed system role
     */
    public void setRole(SystemRole role) {
        this.role = role;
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