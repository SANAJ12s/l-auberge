package ca.ulaval.glo4002.consulate.interfaces.rest.filters;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RateLimiterTest {

    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");
    private static final Duration A_MINUTE = Duration.ofMinutes(1);
    private static final String A_CLIENT = "203.0.113.1";
    private static final String ANOTHER_CLIENT = "203.0.113.2";

    private final MutableClock clock = new MutableClock(NOW);

    @Test
    void givenRequestsWithinTheLimit_whenTryAcquire_thenAllowsThem() {
        RateLimiter limiter = new RateLimiter(2, A_MINUTE, clock);

        assertTrue(limiter.tryAcquire(A_CLIENT));
        assertTrue(limiter.tryAcquire(A_CLIENT));
    }

    @Test
    void givenTheLimitReached_whenTryAcquire_thenRefuses() {
        RateLimiter limiter = new RateLimiter(1, A_MINUTE, clock);
        limiter.tryAcquire(A_CLIENT);

        assertFalse(limiter.tryAcquire(A_CLIENT));
    }

    @Test
    void givenTheLimitReachedByAClient_whenAnotherClientTryAcquire_thenAllows() {
        RateLimiter limiter = new RateLimiter(1, A_MINUTE, clock);
        limiter.tryAcquire(A_CLIENT);

        assertTrue(limiter.tryAcquire(ANOTHER_CLIENT));
    }

    @Test
    void givenTheLimitReached_whenTheWindowEnds_thenAllowsAgain() {
        RateLimiter limiter = new RateLimiter(1, A_MINUTE, clock);
        limiter.tryAcquire(A_CLIENT);

        clock.now = NOW.plus(A_MINUTE);

        assertTrue(limiter.tryAcquire(A_CLIENT));
    }

    @Test
    void givenANonPositiveLimit_whenCreating_thenThrows() {
        assertThrows(IllegalArgumentException.class, () -> new RateLimiter(0, A_MINUTE, clock));
    }

    private static final class MutableClock extends Clock {

        private Instant now;

        private MutableClock(Instant now) {
            this.now = now;
        }

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }
    }
}
