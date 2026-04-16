package edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.TooManyLoginAttemptsException;

/**
 * Service responsible for protecting login endpoints
 * against brute-force attacks by limiting repeated failures.
 */
public interface LoginRateLimitService {

    /**
     * Checks whether login is currently allowed.
     *
     * @param organizationName normalized organization name
     * @param email normalized email
     * @throws TooManyLoginAttemptsException
     * if login is temporarily blocked
     */
    void checkLoginAllowed(
            String organizationName,
            String email
    );

    /**
     * Records a failed login attempt.
     *
     * @param organizationName normalized organization name
     * @param email normalized email
     */
    void recordFailedLogin(
            String organizationName,
            String email
    );

    /**
     * Clears recorded failures after successful login.
     *
     * @param organizationName normalized organization name
     * @param email normalized email
     */
    void recordSuccessfulLogin(
            String organizationName,
            String email
    );
}
