package ca.ulaval.glo4002.inn.interfaces.rest.mappers.exceptions;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.travellers.exceptions.StayNotFoundException;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.ExceptionResponse;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StayNotFoundExceptionMapperTest {

    private static final StayNotFoundException AN_EXCEPTION = new StayNotFoundException("EX-4417-Q");

    private final StayNotFoundExceptionMapper mapper = new StayNotFoundExceptionMapper();

    @Test
    void whenMappingException_thenResponseIsNotFound() {
        Response response = mapper.toResponse(AN_EXCEPTION);

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
    }

    @Test
    void whenMappingException_thenBodyCarriesErrorAndDescription() {
        Response response = mapper.toResponse(AN_EXCEPTION);

        ExceptionResponse body = (ExceptionResponse) response.getEntity();
        assertEquals("STAY_NOT_FOUND", body.error);
        assertEquals("no ongoing stay for existence number EX-4417-Q", body.description);
    }
}
