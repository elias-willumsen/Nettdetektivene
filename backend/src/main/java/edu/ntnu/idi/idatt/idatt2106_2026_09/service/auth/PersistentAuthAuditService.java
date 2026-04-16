package edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.auth.AuthAuditEvent;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.AuthAuditEventType;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.auth.AuthAuditEventRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Persists authentication audit events for traceability and monitoring.
 */
@Service
@RequiredArgsConstructor
public class PersistentAuthAuditService implements AuthAuditService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PersistentAuthAuditService.class);

    private final AuthAuditEventRepository authAuditEventRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logLoginSuccess(User user) {
        recordEvent(
                AuthAuditEventType.LOGIN_SUCCESS,
                user,
                null,
                null,
                "User authenticated successfully"
        );
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logLoginFailure(String organizationName, String email) {
        recordEvent(
                AuthAuditEventType.LOGIN_FAILURE,
                null,
                organizationName,
                email,
                "Authentication attempt rejected"
        );
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logTokenRefresh(User user) {
        recordEvent(
                AuthAuditEventType.TOKEN_REFRESH,
                user,
                null,
                null,
                "Refresh token rotated successfully"
        );
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logLogout(User user) {
        recordEvent(
                AuthAuditEventType.LOGOUT,
                user,
                null,
                null,
                "Refresh token revoked during logout"
        );
    }

    private void recordEvent(
            AuthAuditEventType eventType,
            User user,
            String organizationName,
            String email,
            String details
    ) {
        AuthAuditEvent event = new AuthAuditEvent();
        event.setEventType(eventType);
        event.setDetails(details);

        if (user != null) {
            event.setUserEmployeeId(user.getEmployeeId());
            event.setUserEmail(normalize(user.getEmail()));

            if (user.getOrganization() != null) {
                event.setOrganizationId(user.getOrganization().getId());
                event.setOrganizationName(normalize(user.getOrganization().getName()));
            }
        } else {
            event.setOrganizationName(normalize(organizationName));
            event.setUserEmail(normalize(email));
        }

        try {
            authAuditEventRepository.saveAndFlush(event);
            logRecordedEvent(event);
        } catch (RuntimeException exception) {
            LOGGER.error(
                    "Failed to persist auth audit event: type={}, organization={}, userEmail={}",
                    eventType,
                    event.getOrganizationName(),
                    event.getUserEmail(),
                    exception
            );
        }
    }

    private void logRecordedEvent(AuthAuditEvent event) {
        if (event.getEventType() == AuthAuditEventType.LOGIN_FAILURE) {
            LOGGER.warn(
                    "Recorded auth audit event: type={}, organization={}, userEmail={}",
                    event.getEventType(),
                    event.getOrganizationName(),
                    event.getUserEmail()
            );
            return;
        }

        LOGGER.info(
                "Recorded auth audit event: type={}, organization={}, userEmail={}",
                event.getEventType(),
                event.getOrganizationName(),
                event.getUserEmail()
        );
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }

        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }
}
