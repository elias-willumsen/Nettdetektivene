package edu.ntnu.idi.idatt.idatt2106_2026_09.model.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.AuthAuditEventType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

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
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 64)
    private AuthAuditEventType eventType;

    @Column(name = "organization_id")
    private UUID organizationId;

    @Column(name = "organization_name", length = 255)
    private String organizationName;

    @Column(name = "user_employee_id")
    private UUID userEmployeeId;

    @Column(name = "user_email", length = 255)
    private String userEmail;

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
