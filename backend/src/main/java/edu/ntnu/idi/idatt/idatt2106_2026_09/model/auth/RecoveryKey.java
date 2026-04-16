package edu.ntnu.idi.idatt.idatt2106_2026_09.model.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.Organization;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * JPA entity representing a hashed recovery key for user password recovery.
 */
@Entity
@Table(name = "recovery_keys")
@Getter
@Setter
@NoArgsConstructor
public class RecoveryKey {

    /** Immutable UUID primary key for the recovery key record. */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, updatable = false)
    private UUID id;

    /** Hashed recovery key value used during account recovery. */
    @NotBlank
    @Size(max = 255)
    @Column(name = "key_hash", nullable = false, length = 255)
    private String keyHash;

    /** User that owns this recovery key. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_employee_id", nullable = false)
    private User user;

    /** Organization that owns this recovery key. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false, updatable = false)
    private Organization organization;

    /** Flag indicating whether the recovery key has already been used. */
    @Column(name = "used", nullable = false)
    private boolean used = false;

    /** Timestamp for when the recovery key was created. */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /** Initializes the creation timestamp before the entity is first persisted. */
    @PrePersist
    protected void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}
