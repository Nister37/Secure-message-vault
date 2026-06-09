package be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.security;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.exceptions.TooManyLoginAttemptsException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Small in-memory guard against repeated failed login attempts.
 *
 * <p>The limiter is intentionally local to this application process and keyed
 * by normalized username plus remote address. It is enough for the local
 * recruitment task, but it is not a distributed rate limiter.</p>
 */
@Service
@Slf4j
public class LoginAttemptRateLimiter {
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final Duration LOCKOUT_WINDOW = Duration.ofMinutes(15);
    private static final int MAX_LOG_VALUE_LENGTH = 80;
    private final Map<String, LoginAttemptWindow> failedAttempts = new ConcurrentHashMap<>();

    public void ensureLoginAllowed(String username, String remoteAddress) {
        String key = key(username, remoteAddress);
        LoginAttemptWindow attemptWindow = failedAttempts.get(key);
        if (attemptWindow == null) {
            return;
        }

        Instant now = Instant.now();
        if (attemptWindow.expiresAt().isBefore(now)) {
            failedAttempts.remove(key, attemptWindow);
            return;
        }

        if (attemptWindow.failures() >= MAX_FAILED_ATTEMPTS) {
            log.warn(
                    "Blocked login attempt for username={} remoteAddress={}",
                    safeForLog(username),
                    safeForLog(remoteAddress)
            );
            throw new TooManyLoginAttemptsException();
        }
    }

    public void recordFailedLogin(String username, String remoteAddress) {
        String key = key(username, remoteAddress);
        LoginAttemptWindow attemptWindow = failedAttempts.compute(key, (ignored, current) -> {
            Instant now = Instant.now();
            if (current == null || current.expiresAt().isBefore(now)) {
                return new LoginAttemptWindow(1, now.plus(LOCKOUT_WINDOW));
            }

            return new LoginAttemptWindow(
                    current.failures() + 1,
                    current.expiresAt()
            );
        });

        log.warn(
                "Failed login attempt for username={} remoteAddress={} failures={}",
                safeForLog(username),
                safeForLog(remoteAddress),
                attemptWindow.failures()
        );
    }

    public void recordSuccessfulLogin(String username, String remoteAddress) {
        failedAttempts.remove(key(username, remoteAddress));
        log.info(
                "Successful login for username={} remoteAddress={}",
                safeForLog(username),
                safeForLog(remoteAddress)
        );
    }

    private String key(String username, String remoteAddress) {
        return username + "|" + remoteAddress;
    }

    private String safeForLog(String value) {
        if (value == null || value.isBlank()) {
            return "<blank>";
        }

        String sanitized = value.replaceAll("[\\r\\n\\t]", "_");
        if (sanitized.length() <= MAX_LOG_VALUE_LENGTH) {
            return sanitized;
        }

        return sanitized.substring(0, MAX_LOG_VALUE_LENGTH) + "...";
    }

    private record LoginAttemptWindow(int failures, Instant expiresAt) {}
}
