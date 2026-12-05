
package ca.ulaval.glo4002.inn.interfaces.rest.mappers.exceptions;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.NoNightExecutedException;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.ExceptionResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NoNightExecutedExceptionMapperTest {

    private static final String NO_NIGHT_EXECUTED_ERROR = "NO_NIGHT_EXECUTED";
    private static final String EXPECTED_DESCRIPTION = "no night has been executed yet";
    private static final NoNightExecutedException AN_EXCEPTION = new NoNightExecutedException();

    private final NoNightExecutedExceptionMapper mapper = new NoNightExecutedExceptionMapper();

    @Test
    void whenMappingException_thenResponseIsNotFound() {
        Response response = mapper.toResponse(AN_EXCEPTION);

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
    }

    @Test
    void whenMappingException_thenResponseHasJsonContentType() {
        Response response = mapper.toResponse(AN_EXCEPTION);

        assertEquals(MediaType.APPLICATION_JSON_TYPE, response.getMediaType());
    }

    @Test
    void whenMappingException_thenBodyCarriesErrorAndDescription() {
        Response response = mapper.toResponse(AN_EXCEPTION);

        ExceptionResponse body = (ExceptionResponse) response.getEntity();
        assertEquals(NO_NIGHT_EXECUTED_ERROR, body.error);
        assertEquals(EXPECTED_DESCRIPTION, body.description);
    }
}
