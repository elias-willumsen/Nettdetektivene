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

    /**
     * Log successful user login
     *
     * @param user authenticated user
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logLoginSuccess(User user) {
        recordEvent(
                AuthAuditEventType.LOGIN_SUCCESS,
                user,
                "User authenticated successfully"
        );
    }

    /**
     * Log unsuccessful user login
     *
     * @param username normalized username
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logLoginFailure(String username) {
        recordEvent(
                AuthAuditEventType.LOGIN_FAILURE,
                null,
                "Authentication attempt rejected"
        );
    }

    /**
     * Log login token refresh
     *
     * @param user authenticated user
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logTokenRefresh(User user) {
        recordEvent(
                AuthAuditEventType.TOKEN_REFRESH,
                user,
                "Refresh token rotated successfully"
        );
    }

    /**
     * Log expired user token session
     *
     * @param user user whose session was revoked
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logLogout(User user) {
        recordEvent(
                AuthAuditEventType.LOGOUT,
                user,
                "Refresh token revoked during logout"
        );
    }

    private void recordEvent(
            AuthAuditEventType eventType,
            User user,
            String details
    ) {
        AuthAuditEvent event = new AuthAuditEvent();
        event.setEventType(eventType);
        event.setDetails(details);

        if (user != null) {
            event.setUsername(user.getUsername());
        }

        try {
            authAuditEventRepository.saveAndFlush(event);
            logRecordedEvent(event);
        } catch (RuntimeException exception) {
            LOGGER.error(
                    "Failed to persist auth audit event: type={}, username={}",
                    eventType,
                    event.getUsername(),
                    exception
            );
        }
    }

    private void logRecordedEvent(AuthAuditEvent event) {
        if (event.getEventType() == AuthAuditEventType.LOGIN_FAILURE) {
            LOGGER.warn(
                    "Recorded auth audit event: type={}, username={}",
                    event.getEventType(),
                    event.getUsername()
            );
            return;
        }

        LOGGER.info(
                "Recorded auth audit event: type={}, username={}",
                event.getEventType(),
                event.getUsername()
        );
    }
}
