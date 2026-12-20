package ca.ulaval.glo4002.consulate.interfaces.rest.filters;

import org.junit.jupiter.api.Test;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class NoStoreCacheFilterTest {

    private final ContainerRequestContext request = mock(ContainerRequestContext.class);
    private final ContainerResponseContext response = mock(ContainerResponseContext.class);
    private final MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();

    @Test
    void givenAResponseWithoutCacheControl_whenFilter_thenForbidsStoringIt() {
        when(response.getHeaders()).thenReturn(headers);

        new NoStoreCacheFilter().filter(request, response);

        assertEquals("no-store", headers.getFirst(HttpHeaders.CACHE_CONTROL));
    }

    @Test
    void givenAResponseWithCacheControl_whenFilter_thenKeepsIt() {
        headers.add(HttpHeaders.CACHE_CONTROL, "max-age=60");
        when(response.getHeaders()).thenReturn(headers);

        new NoStoreCacheFilter().filter(request, response);

        assertEquals("max-age=60", headers.getFirst(HttpHeaders.CACHE_CONTROL));
    }
}
