package extension.util;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * RateLimiter – Shared sliding-window rate limiter for the AI Assistant.
 *
 * Tracks request timestamps in a sliding window. If the number of requests
 * in the window exceeds the configured maximum, further requests are blocked
 * until the oldest request falls outside the window.
 *
 * Defaults (overridable in config.properties):
 *   RATE_LIMIT_REQUESTS = 20   (max requests per window)
 *   RATE_LIMIT_WINDOW_SECONDS = 60  (window size in seconds)
 *
 * With defaults, 10 users sharing the key get ~2 requests per minute each.
 */
public final class RateLimiter {

    private static final int DEFAULT_MAX_REQUESTS    = 20;
    private static final int DEFAULT_WINDOW_SECONDS  = 60;

    private static final int MAX_REQUESTS;
    private static final long WINDOW_MILLIS;

    // Shared across all dialog instances
    private static final Deque<Long> requestTimestamps = new ArrayDeque<>();

    static {
        int maxReq = DEFAULT_MAX_REQUESTS;
        int windowSec = DEFAULT_WINDOW_SECONDS;
        try {
            String r = ConfigLoader.getProperty("RATE_LIMIT_REQUESTS");
            String w = ConfigLoader.getProperty("RATE_LIMIT_WINDOW_SECONDS");
            if (r != null && !r.isBlank()) maxReq    = Integer.parseInt(r.trim());
            if (w != null && !w.isBlank()) windowSec = Integer.parseInt(w.trim());
        } catch (NumberFormatException ignored) {}
        MAX_REQUESTS  = maxReq;
        WINDOW_MILLIS = windowSec * 1000L;
    }

    private RateLimiter() {}

    /**
     * Attempt to record a new request.
     *
     * @return true if the request is allowed, false if the limit is reached
     */
    public static synchronized boolean tryAcquire() {
        long now = Instant.now().toEpochMilli();
        long cutoff = now - WINDOW_MILLIS;

        // Drop timestamps outside the window
        while (!requestTimestamps.isEmpty() && requestTimestamps.peekFirst() < cutoff) {
            requestTimestamps.pollFirst();
        }

        if (requestTimestamps.size() >= MAX_REQUESTS) {
            return false;
        }

        requestTimestamps.addLast(now);
        return true;
    }

    /**
     * How many seconds until the oldest request leaves the window.
     */
    public static synchronized long secondsUntilReset() {
        if (requestTimestamps.isEmpty()) return 0;
        long oldest = requestTimestamps.peekFirst();
        long resetAt = oldest + WINDOW_MILLIS;
        long diff = (resetAt - Instant.now().toEpochMilli()) / 1000;
        return Math.max(0, diff);
    }

    public static int getMaxRequests()   { return MAX_REQUESTS; }
    public static long getWindowSeconds() { return WINDOW_MILLIS / 1000; }
}
