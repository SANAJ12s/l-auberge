package ca.ulaval.glo4002.consulate.interfaces.rest.mappers.exceptions;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.hearing.NoHearingHeldException;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.ExceptionResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NoHearingHeldExceptionMapperTest {

    private final NoHearingHeldExceptionMapper mapper = new NoHearingHeldExceptionMapper();

    @Test
    void whenMappingNoHearingHeldException_thenReturnsExpectedNotFoundResponse() {
        Response response = mapper.toResponse(new NoHearingHeldException());
        ExceptionResponse exceptionResponse = (ExceptionResponse) response.getEntity();

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
        assertEquals(MediaType.APPLICATION_JSON_TYPE, response.getMediaType());
        assertEquals("NO_HEARING_HELD", exceptionResponse.error);
        assertEquals("no hearing has been held yet", exceptionResponse.description);
    }
}
