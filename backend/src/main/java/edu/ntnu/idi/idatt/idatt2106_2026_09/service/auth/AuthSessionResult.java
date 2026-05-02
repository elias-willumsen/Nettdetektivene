package edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.LoginResponse;

/**
 * Internal holder returned by {@link AuthService} after a successful login or refresh.
 * The {@code rawRefreshToken} must be delivered to the client as an httpOnly cookie
 * and must never be included in the JSON response body.
 *
 * @param loginResponse client-facing response body (access token, expiry, username, role)
 * @param rawRefreshToken plaintext refresh token value to set as an httpOnly cookie
 */
public record AuthSessionResult(LoginResponse loginResponse, String rawRefreshToken) {
}
