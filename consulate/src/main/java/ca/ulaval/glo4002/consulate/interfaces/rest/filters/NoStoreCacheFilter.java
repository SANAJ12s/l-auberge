package ca.ulaval.glo4002.consulate.interfaces.rest.filters;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.ext.Provider;

/*
 * The state of the consulate changes with every request: no browser, proxy or CDN may serve a stored copy of a response.
 */
@Provider
public class NoStoreCacheFilter implements ContainerResponseFilter {

    private static final String NO_STORE = "no-store";

    @Override
    public void filter(ContainerRequestContext request, ContainerResponseContext response) {
        if (!response.getHeaders().containsKey(HttpHeaders.CACHE_CONTROL)) {
            response.getHeaders().add(HttpHeaders.CACHE_CONTROL, NO_STORE);
        }
    }
}
