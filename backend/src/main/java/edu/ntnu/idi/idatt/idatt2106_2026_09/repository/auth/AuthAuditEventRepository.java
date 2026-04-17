package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.auth.AuthAuditEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repository for persisted authentication audit events.
 */
@Repository
public interface AuthAuditEventRepository extends JpaRepository<AuthAuditEvent, UUID> {
}
