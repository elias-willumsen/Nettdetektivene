package edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums;

/**
 * Supported authentication audit event types.
 */
public enum AuthAuditEventType {
    /** Login successful */
    LOGIN_SUCCESS,
    /** Login failed */
    LOGIN_FAILURE,
    /** Token refreshed  */
    TOKEN_REFRESH,
    /** User logout */
    LOGOUT
}
