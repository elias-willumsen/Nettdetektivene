package edu.ntnu.idi.idatt.idatt2106_2026_09.model.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.AuthAuditEventType;
import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.ValidationConstants;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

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

    /** The identifier of the event */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(columnDefinition = "BINARY(16)")
    private UUID id;

    /** The username involved in the event */
    @Column(nullable = false, updatable = false)
    private String username;

    /** The type of event */
    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 64)
    private AuthAuditEventType eventType;

    /** The details of the event */
    @Column(name = "details", length = ValidationConstants.DESCRIPTION_MAX)
    private String details;

    /** The timestamp authentication audit occurred */
    @Column(name = "occurred_at", nullable = false, updatable = false)
    private LocalDateTime occurredAt;

    /** Initializes creation timestamp before first persist. */
    @PrePersist
    protected void prePersist() {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
