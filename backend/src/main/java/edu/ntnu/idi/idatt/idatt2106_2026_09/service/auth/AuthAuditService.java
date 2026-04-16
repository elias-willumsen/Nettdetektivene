package edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;

/**
 * Service abstraction for authentication audit events.
 */
public interface AuthAuditService {

    /**
     * Logs a successful login for a user.
     *
     * @param user authenticated user
     */
    void logLoginSuccess(User user);

    /**
     * Logs a failed login attempt.
     *
     * @param organizationName normalized organization name
     * @param email normalized email address
     */
    void logLoginFailure(String organizationName, String email);

    /**
     * Logs a successful refresh-token rotation.
     *
     * @param user authenticated user
     */
    void logTokenRefresh(User user);

    /**
     * Logs a logout event for a user.
     *
     * @param user user whose session was revoked
     */
    void logLogout(User user);
}
