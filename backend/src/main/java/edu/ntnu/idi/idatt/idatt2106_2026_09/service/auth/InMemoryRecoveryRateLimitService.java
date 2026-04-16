package edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.TooManyLoginAttemptsException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe in-memory recovery verification rate limiter.
 */
@Service
public class InMemoryRecoveryRateLimitService implements RecoveryRateLimitService {

    private static final int MAX_ATTEMPTS = 5;
    private static final Duration WINDOW_DURATION = Duration.ofMinutes(5);
    private static final Duration LOCK_DURATION = Duration.ofMinutes(10);

    private final Map<String, AttemptInfo> attempts = new ConcurrentHashMap<>();

    @Override
    public void checkRecoveryAllowed(
            String organizationName,
            String email
    ) {
        String key = buildKey(organizationName, email);
        AttemptInfo info = attempts.get(key);

        if (info == null) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        if (info.lockUntil != null && now.isBefore(info.lockUntil)) {
            throw new TooManyLoginAttemptsException("Too many recovery attempts. Please try again later.");
        }

        if (info.lastAttempt != null && info.lastAttempt.plus(WINDOW_DURATION).isBefore(now)) {
            attempts.remove(key, info);
        }
    }

    @Override
    public void recordFailedRecovery(
            String organizationName,
            String email
    ) {
        String key = buildKey(organizationName, email);
        LocalDateTime now = LocalDateTime.now();

        attempts.compute(key, (ignored, existingInfo) -> {
            AttemptInfo info = existingInfo;
            if (info == null || (info.lastAttempt != null && info.lastAttempt.plus(WINDOW_DURATION).isBefore(now))) {
                info = new AttemptInfo();
            }

            info.failedAttempts++;
            info.lastAttempt = now;
            if (info.failedAttempts >= MAX_ATTEMPTS) {
                info.lockUntil = now.plus(LOCK_DURATION);
            }
            return info;
        });
    }

    @Override
    public void recordSuccessfulRecovery(
            String organizationName,
            String email
    ) {
        attempts.remove(buildKey(organizationName, email));
    }

    private String buildKey(
            String organizationName,
            String email
    ) {
        return organizationName + "|" + email;
    }

    private static final class AttemptInfo {
        private int failedAttempts;
        private LocalDateTime lastAttempt;
        private LocalDateTime lockUntil;
    }
}
