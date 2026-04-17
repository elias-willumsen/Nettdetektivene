package edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.TooManyLoginAttemptsException;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe in-memory login rate limiter.
 * Limits repeated failed login attempts to prevent brute-force attacks.
 */
@Service
public class InMemoryLoginRateLimitService implements LoginRateLimitService {

    /** Maximum failed login attempts before blocking. */
    private static final int MAX_ATTEMPTS = 5;

    /** Time window during which attempts are counted. */
    private static final Duration WINDOW_DURATION = Duration.ofMinutes(5);

    /** Time period after which login is unlocked. */
    private static final Duration LOCK_DURATION = Duration.ofMinutes(10);

    /** Stores attempt tracking per username key. */
    private final Map<String, AttemptInfo> attempts = new ConcurrentHashMap<>();

    /**
     * Check if login is allowed
     *
     * @param username username
     */
    @Override
    public void checkLoginAllowed(String username) {
        String key = buildKey(username);
        Instant now = Instant.now();

        attempts.computeIfPresent(key, (k, info) -> {
            if (info.lockUntil != null && now.isAfter(info.lockUntil)) {
                return null;
            }
            if (info.lastAttempt != null && now.isAfter(info.lastAttempt.plus(WINDOW_DURATION))) {
                return null;
            }
            return info;
        });

        AttemptInfo info = attempts.get(key);
        if (info != null && info.lockUntil != null && now.isBefore(info.lockUntil)) {
            throw new TooManyLoginAttemptsException("Too many login attempts. Please try again later.");
        }
    }

    /**
     * Record failed login
     *
     * @param username username
     */
    @Override
    public void recordFailedLogin(
            String username
    ) {
        String key = buildKey(username);
        Instant now = Instant.now();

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

    /**
     * Record successful login
     *
     * @param username username
     */
    @Override
    public void recordSuccessfulLogin(
            String username
    ) {
        String key = buildKey(username);
        attempts.remove(key);
    }

    /**
     * Builds a unique key per user.
     *
     * @param username username
     * @return unique rate-limit key
     */
    private String buildKey(
            String username
    ) {
        MessageDigest md = null;
        try {
            md = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
        return Arrays.toString(md.digest(username.getBytes(StandardCharsets.UTF_8)));
    }

    /**
     * Internal structure storing attempt metadata.
     */
    private static final class AttemptInfo {
        private int failedAttempts;
        private Instant lastAttempt;
        private Instant lockUntil;
    }
}
