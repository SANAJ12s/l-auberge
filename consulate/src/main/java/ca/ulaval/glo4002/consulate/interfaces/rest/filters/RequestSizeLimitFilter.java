package ca.ulaval.glo4002.consulate.interfaces.rest.filters;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.PreMatching;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

/*
 * Deployment safeguard: refuses request bodies larger than MAX_REQUEST_BODY_BYTES, including bodies sent without a
 * Content-Length (those are read up to the limit, then handed on from memory). Disabled when the variable is not set
 * (local runs and tests).
 */
@Provider
@PreMatching
@Priority(Priorities.AUTHENTICATION + 2)
public class RequestSizeLimitFilter implements ContainerRequestFilter {

    private static final String MAX_BODY_BYTES_VARIABLE = "MAX_REQUEST_BODY_BYTES";
    private static final long DISABLED = 0;

    private final long maxBodyBytes;

    public RequestSizeLimitFilter() {
        this(maxBodyBytesFromEnvironment());
    }

    RequestSizeLimitFilter(long maxBodyBytes) {
        this.maxBodyBytes = maxBodyBytes;
    }

    @Override
    public void filter(ContainerRequestContext request) {
        if (maxBodyBytes <= DISABLED) {
            return;
        }
        if (request.getLength() > maxBodyBytes) {
            request.abortWith(Response.status(Response.Status.REQUEST_ENTITY_TOO_LARGE).build());
            return;
        }
        byte[] body = readAtMostOneByteOverTheLimit(request.getEntityStream());
        if (body.length > maxBodyBytes) {
            request.abortWith(Response.status(Response.Status.REQUEST_ENTITY_TOO_LARGE).build());
            return;
        }
        request.setEntityStream(new ByteArrayInputStream(body));
    }

    private byte[] readAtMostOneByteOverTheLimit(InputStream body) {
        try {
            return body.readNBytes((int) Math.min(maxBodyBytes + 1, Integer.MAX_VALUE));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static long maxBodyBytesFromEnvironment() {
        String value = System.getenv(MAX_BODY_BYTES_VARIABLE);
        return value == null || value.isBlank() ? DISABLED : Long.parseLong(value.trim());
    }
}
