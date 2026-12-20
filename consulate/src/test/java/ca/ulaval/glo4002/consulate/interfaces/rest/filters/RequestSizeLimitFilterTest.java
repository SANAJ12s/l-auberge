package ca.ulaval.glo4002.consulate.interfaces.rest.filters;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RequestSizeLimitFilterTest {

    private static final long MAX_BYTES = 8;
    private static final long UNKNOWN_LENGTH = -1;

    @Mock
    private ContainerRequestContext request;

    @Test
    void givenTheLimitDisabled_whenFilter_thenLeavesTheRequestAlone() {
        new RequestSizeLimitFilter(0).filter(request);

        verify(request, never()).abortWith(any());
        verify(request, never()).setEntityStream(any());
    }

    @Test
    void givenADeclaredLengthOverTheLimit_whenFilter_thenRefusesWithPayloadTooLarge() {
        when(request.getLength()).thenReturn((int) MAX_BYTES + 1);

        new RequestSizeLimitFilter(MAX_BYTES).filter(request);

        ArgumentCaptor<Response> response = ArgumentCaptor.forClass(Response.class);
        verify(request).abortWith(response.capture());
        assertEquals(Response.Status.REQUEST_ENTITY_TOO_LARGE.getStatusCode(), response.getValue().getStatus());
    }

    @Test
    void givenABodyWithinTheLimit_whenReadingIt_thenReadsItWhole() throws IOException {
        byte[] body = "12345678".getBytes();

        InputStream limited = filteredStreamOf(body);

        assertArrayEquals(body, limited.readAllBytes());
    }

    @Test
    void givenAnUndeclaredBodyOverTheLimit_whenFilter_thenRefusesWithPayloadTooLarge() {
        when(request.getLength()).thenReturn((int) UNKNOWN_LENGTH);
        when(request.getEntityStream()).thenReturn(new ByteArrayInputStream("123456789".getBytes()));

        new RequestSizeLimitFilter(MAX_BYTES).filter(request);

        ArgumentCaptor<Response> response = ArgumentCaptor.forClass(Response.class);
        verify(request).abortWith(response.capture());
        assertEquals(Response.Status.REQUEST_ENTITY_TOO_LARGE.getStatusCode(), response.getValue().getStatus());
    }

    private InputStream filteredStreamOf(byte[] body) {
        when(request.getLength()).thenReturn((int) UNKNOWN_LENGTH);
        when(request.getEntityStream()).thenReturn(new ByteArrayInputStream(body));
        new RequestSizeLimitFilter(MAX_BYTES).filter(request);
        ArgumentCaptor<InputStream> stream = ArgumentCaptor.forClass(InputStream.class);
        verify(request).setEntityStream(stream.capture());
        return stream.getValue();
    }
}
