package ca.ulaval.glo4002.consulate.interfaces.rest.filters;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OriginSecretFilterTest {

    private static final String THE_SECRET = "the-secret";
    private static final String A_PROTECTED_PATH = "orders";
    private static final String HEARTBEAT_PATH = "heartbeat";

    @Mock
    private ContainerRequestContext request;
    @Mock
    private UriInfo uriInfo;

    @BeforeEach
    void setUp() {
        when(request.getUriInfo()).thenReturn(uriInfo);
        when(uriInfo.getPath()).thenReturn(A_PROTECTED_PATH);
    }

    @Test
    void givenNoConfiguredSecret_whenFilter_thenLetsTheRequestThrough() {
        new OriginSecretFilter(null).filter(request);

        verify(request, never()).abortWith(any());
    }

    @Test
    void givenTheRightSecret_whenFilter_thenLetsTheRequestThrough() {
        when(request.getHeaderString(OriginSecretFilter.ORIGIN_SECRET_HEADER)).thenReturn(THE_SECRET);

        new OriginSecretFilter(THE_SECRET).filter(request);

        verify(request, never()).abortWith(any());
    }

    @Test
    void givenAWrongSecret_whenFilter_thenRefusesTheRequest() {
        when(request.getHeaderString(OriginSecretFilter.ORIGIN_SECRET_HEADER)).thenReturn("another-secret");

        new OriginSecretFilter(THE_SECRET).filter(request);

        assertEquals(Response.Status.FORBIDDEN.getStatusCode(), abortStatus());
    }

    @Test
    void givenNoSecretHeader_whenFilter_thenRefusesTheRequest() {
        new OriginSecretFilter(THE_SECRET).filter(request);

        assertEquals(Response.Status.FORBIDDEN.getStatusCode(), abortStatus());
    }

    @Test
    void givenTheHeartbeatPath_whenFilter_thenLetsTheRequestThroughWithoutSecret() {
        when(uriInfo.getPath()).thenReturn(HEARTBEAT_PATH);

        new OriginSecretFilter(THE_SECRET).filter(request);

        verify(request, never()).abortWith(any());
    }

    private int abortStatus() {
        ArgumentCaptor<Response> response = ArgumentCaptor.forClass(Response.class);
        verify(request).abortWith(response.capture());
        return response.getValue().getStatus();
    }
}
