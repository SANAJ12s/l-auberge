package ca.ulaval.glo4002.consulate.interfaces.rest.filters;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.PreMatching;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

/*
 * Deployment safeguard: when ORIGIN_SECRET is set, only requests carrying it in X-Origin-Secret are served, so the API
 * can only be reached through the frontend's proxy. Disabled when the variable is not set (local runs and tests).
 * The heartbeat stays open for the hosting platform's health checks.
 */
@Provider
@PreMatching
@Priority(Priorities.AUTHENTICATION)
public class OriginSecretFilter implements ContainerRequestFilter {

    public static final String ORIGIN_SECRET_HEADER = "X-Origin-Secret";
    private static final String ORIGIN_SECRET_VARIABLE = "ORIGIN_SECRET";
    private static final String UNPROTECTED_PATH = "heartbeat";

    private final byte[] expectedSecret;

    public OriginSecretFilter() {
        this(System.getenv(ORIGIN_SECRET_VARIABLE));
    }

    OriginSecretFilter(String expectedSecret) {
        boolean isConfigured = expectedSecret != null && !expectedSecret.isBlank();
        this.expectedSecret = isConfigured ? expectedSecret.getBytes(StandardCharsets.UTF_8) : null;
    }

    @Override
    public void filter(ContainerRequestContext request) {
        if (expectedSecret == null || isUnprotected(request)) {
            return;
        }
        String providedSecret = request.getHeaderString(ORIGIN_SECRET_HEADER);
        if (providedSecret == null
                || !MessageDigest.isEqual(expectedSecret, providedSecret.getBytes(StandardCharsets.UTF_8))) {
            request.abortWith(Response.status(Response.Status.FORBIDDEN).build());
        }
    }

    private boolean isUnprotected(ContainerRequestContext request) {
        String path = request.getUriInfo().getPath();
        return UNPROTECTED_PATH.equals(path.startsWith("/") ? path.substring(1) : path);
    }
}
