package ca.ulaval.glo4002.consulate.interfaces.rest.filters;

import java.time.Clock;
import java.time.Duration;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RateLimitFilterTest {

    private static final int TOO_MANY_REQUESTS = 429;
    private static final String A_VISITOR = "198.51.100.7";
    private static final String FORWARDED_FOR = A_VISITOR + ", 10.0.0.1";

    @Mock
    private ContainerRequestContext request;

    @Test
    void givenNoLimits_whenFilter_thenLetsTheRequestThrough() {
        when(request.getMethod()).thenReturn("POST");
        RateLimitFilter filter = new RateLimitFilter(Optional.empty(), Optional.empty());

        filter.filter(request);

        verify(request, never()).abortWith(any());
    }

    @Test
    void givenAWriteOverItsLimit_whenFilter_thenRefusesWithTooManyRequests() {
        when(request.getMethod()).thenReturn("POST");
        when(request.getHeaderString("X-Forwarded-For")).thenReturn(FORWARDED_FOR);
        RateLimitFilter filter = new RateLimitFilter(Optional.empty(), Optional.of(aLimiterOf(1)));
        filter.filter(request);

        filter.filter(request);

        ArgumentCaptor<Response> response = ArgumentCaptor.forClass(Response.class);
        verify(request).abortWith(response.capture());
        assertEquals(TOO_MANY_REQUESTS, response.getValue().getStatus());
    }

    @Test
    void givenOnlyAWriteLimit_whenFilteringReads_thenLetsThemThrough() {
        when(request.getMethod()).thenReturn("GET");
        RateLimitFilter filter = new RateLimitFilter(Optional.empty(), Optional.of(aLimiterOf(1)));
        filter.filter(request);

        filter.filter(request);

        verify(request, never()).abortWith(any());
    }

    @Test
    void givenAReadOverItsLimit_whenFilter_thenRefuses() {
        when(request.getMethod()).thenReturn("GET");
        RateLimitFilter filter = new RateLimitFilter(Optional.of(aLimiterOf(1)), Optional.empty());
        filter.filter(request);

        filter.filter(request);

        verify(request).abortWith(any());
    }

    private static RateLimiter aLimiterOf(int limit) {
        return new RateLimiter(limit, Duration.ofMinutes(1), Clock.systemUTC());
    }
}
