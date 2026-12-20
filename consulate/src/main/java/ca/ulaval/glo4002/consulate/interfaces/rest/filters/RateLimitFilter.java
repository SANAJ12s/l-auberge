package ca.ulaval.glo4002.consulate.interfaces.rest.filters;

import java.time.Clock;
import java.time.Duration;
import java.util.Optional;
import java.util.Set;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.PreMatching;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

/*
 * Deployment safeguard: limits the requests per client and per minute, with separate budgets for reads and writes.
 * Each budget is disabled unless its environment variable is set (local runs and tests). The client is the first
 * address of X-Forwarded-For, which the frontend's proxy overwrites with the visitor's address.
 */
@Provider
@PreMatching
@Priority(Priorities.AUTHENTICATION + 1)
public class RateLimitFilter implements ContainerRequestFilter {

    private static final String READS_PER_MINUTE_VARIABLE = "RATE_LIMIT_READS_PER_MINUTE";
    private static final String WRITES_PER_MINUTE_VARIABLE = "RATE_LIMIT_WRITES_PER_MINUTE";
    private static final Duration WINDOW_LENGTH = Duration.ofMinutes(1);
    private static final Set<String> READ_METHODS = Set.of("GET", "HEAD", "OPTIONS");
    private static final String FORWARDED_FOR_HEADER = "X-Forwarded-For";
    private static final String UNKNOWN_CLIENT = "unknown";
    private static final int TOO_MANY_REQUESTS = 429;

    private final Optional<RateLimiter> readLimiter;
    private final Optional<RateLimiter> writeLimiter;

    public RateLimitFilter() {
        this(limiterFromEnvironment(READS_PER_MINUTE_VARIABLE), limiterFromEnvironment(WRITES_PER_MINUTE_VARIABLE));
    }

    RateLimitFilter(Optional<RateLimiter> readLimiter, Optional<RateLimiter> writeLimiter) {
        this.readLimiter = readLimiter;
        this.writeLimiter = writeLimiter;
    }

    @Override
    public void filter(ContainerRequestContext request) {
        Optional<RateLimiter> limiter = READ_METHODS.contains(request.getMethod()) ? readLimiter : writeLimiter;
        if (limiter.isPresent() && !limiter.get().tryAcquire(clientOf(request))) {
            request.abortWith(Response.status(TOO_MANY_REQUESTS)
                    .header(HttpHeaders.RETRY_AFTER, WINDOW_LENGTH.toSeconds())
                    .build());
        }
    }

    private static String clientOf(ContainerRequestContext request) {
        String forwardedFor = request.getHeaderString(FORWARDED_FOR_HEADER);
        if (forwardedFor == null || forwardedFor.isBlank()) {
            return UNKNOWN_CLIENT;
        }
        return forwardedFor.split(",")[0].trim();
    }

    private static Optional<RateLimiter> limiterFromEnvironment(String variable) {
        String value = System.getenv(variable);
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(new RateLimiter(Integer.parseInt(value.trim()), WINDOW_LENGTH, Clock.systemUTC()));
    }
}
