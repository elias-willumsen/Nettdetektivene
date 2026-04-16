package edu.ntnu.idi.idatt.idatt2106_2026_09.model.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.AuthAuditEventType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Persistent authentication audit entry used for traceability and monitoring.
 */
@Entity
@Table(name = "auth_audit_events")
@Getter
@Setter
@NoArgsConstructor
public class AuthAuditEvent {

    @Id
    @Column(nullable = false, updatable = false)
    private String username;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 64)
    private AuthAuditEventType eventType;

    @Column(name = "details", length = 500)
    private String details;

    @Column(name = "occurred_at", nullable = false, updatable = false)
    private LocalDateTime occurredAt;

    @PrePersist
    protected void prePersist() {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
