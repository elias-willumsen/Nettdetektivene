package edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth;

/**
 * Service responsible for protecting public account recovery verification
 * endpoints against brute-force attacks.
 */
public interface RecoveryRateLimitService {

    void checkRecoveryAllowed(
            String organizationName,
            String email
    );

    void recordFailedRecovery(
            String organizationName,
            String email
    );

    void recordSuccessfulRecovery(
            String organizationName,
            String email
    );
}
