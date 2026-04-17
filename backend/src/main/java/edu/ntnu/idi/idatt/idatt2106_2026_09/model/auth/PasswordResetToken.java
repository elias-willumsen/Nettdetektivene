package edu.ntnu.idi.idatt.idatt2106_2026_09.model.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * JPA entity representing a one-time password reset token issued after
 * successful recovery-key verification.
 */
@Entity
@Table(name = "password_reset_tokens")
@Getter
@Setter
@NoArgsConstructor
public class PasswordResetToken {

    /** Immutable token identifier embedded into the signed JWT as its JTI. */
    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    /** User that owns this password reset token. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_employee_id", nullable = false)
    private User user;

    /** Expiration timestamp for the reset token. */
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    /** Flag indicating whether the token has already been used. */
    @Column(name = "used", nullable = false)
    private boolean used = false;

    /** Timestamp for when the token was consumed. */
    @Column(name = "used_at")
    private LocalDateTime usedAt;

    /** Timestamp for when the token was created. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
