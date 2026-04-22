package edu.ntnu.idi.idatt.idatt2106_2026_09.model.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * JPA entity representing a server-side hashed refresh token for JWT session renewal.
 */
@Entity
@Table(name = "refresh_tokens")
@Getter
@Setter
@NoArgsConstructor
public class RefreshToken {

    /** Immutable UUID primary key for the refresh token record. */
    @Id
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(nullable = false, updatable = false, columnDefinition = "BINARY(16)")
    private UUID id;

    /** BCrypt-hashed refresh token value. Plaintext tokens are never stored. */
    @Column(name = "token_hash", nullable = false, length = 255)
    private String tokenHash;

    /** User that owns this refresh token. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "username", nullable = false)
    private User user;

    /** Expiration timestamp for the refresh token. */
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    /** Flag indicating whether the refresh token has been revoked. */
    @Column(name = "revoked", nullable = false)
    private boolean revoked = false;

    /** Timestamp for when the refresh token was revoked. */
    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    /** Timestamp for when the refresh token was created. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Initializes the creation timestamp before the entity is first persisted. */
    @PrePersist
    protected void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}
