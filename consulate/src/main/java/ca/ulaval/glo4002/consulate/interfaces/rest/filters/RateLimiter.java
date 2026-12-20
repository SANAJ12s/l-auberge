package ca.ulaval.glo4002.consulate.interfaces.rest.filters;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/*
 * Fixed-window counter per client. The number of tracked clients is bounded so the limiter itself cannot be used to
 * exhaust memory.
 */
public class RateLimiter {

    private static final int MAX_TRACKED_CLIENTS = 10_000;

    private final int limitPerWindow;
    private final Duration windowLength;
    private final Clock clock;
    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    public RateLimiter(int limitPerWindow, Duration windowLength, Clock clock) {
        if (limitPerWindow <= 0) {
            throw new IllegalArgumentException("The rate limit must be positive, received " + limitPerWindow);
        }
        this.limitPerWindow = limitPerWindow;
        this.windowLength = windowLength;
        this.clock = clock;
    }

    public boolean tryAcquire(String clientKey) {
        Instant now = clock.instant();
        if (windows.size() >= MAX_TRACKED_CLIENTS) {
            forgetExpiredWindows(now);
        }
        Window window = windows.compute(clientKey,
                (key, current) -> current == null || current.hasEnded(now, windowLength)
                        ? new Window(now, 1)
                        : current.withOneMoreRequest());
        return window.requestCount() <= limitPerWindow;
    }

    private void forgetExpiredWindows(Instant now) {
        windows.values().removeIf(window -> window.hasEnded(now, windowLength));
        if (windows.size() >= MAX_TRACKED_CLIENTS) {
            windows.clear();
        }
    }

    private record Window(Instant start, int requestCount) {

        boolean hasEnded(Instant now, Duration length) {
            return !now.isBefore(start.plus(length));
        }

        Window withOneMoreRequest() {
            return new Window(start, requestCount + 1);
        }
    }
}
