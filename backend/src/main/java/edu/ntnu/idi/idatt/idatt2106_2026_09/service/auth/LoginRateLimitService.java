package edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.TooManyLoginAttemptsException;

import java.security.NoSuchAlgorithmException;

/**
 * Service responsible for protecting login endpoints
 * against brute-force attacks by limiting repeated failures.
 */
public interface LoginRateLimitService {

    /**
     * Checks whether login is currently allowed.
     *
     * @param username normalized email
     * @throws TooManyLoginAttemptsException
     * if login is temporarily blocked
     */
    void checkLoginAllowed(
            String username
    ) throws NoSuchAlgorithmException;

    /**
     * Records a failed login attempt.
     *
     * @param username normalized email
     */
    void recordFailedLogin(
            String username
    ) throws NoSuchAlgorithmException;

    /**
     * Clears recorded failures after successful login.
     *
     * @param username normalized email
     */
    void recordSuccessfulLogin(
            String username
    ) throws NoSuchAlgorithmException;
}
