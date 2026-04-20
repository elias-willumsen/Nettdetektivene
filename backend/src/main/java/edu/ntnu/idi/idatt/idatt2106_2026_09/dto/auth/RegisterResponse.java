package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth;

/**
 * Response payload returned after a completed registration attempt.
 *
 * @param message result message back to UI
 */
public record RegisterResponse(String message) {
}