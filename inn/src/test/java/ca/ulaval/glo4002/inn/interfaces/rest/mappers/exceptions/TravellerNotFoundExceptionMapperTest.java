package ca.ulaval.glo4002.inn.interfaces.rest.mappers.exceptions;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.travellers.exceptions.TravellerNotFoundException;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.ExceptionResponse;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TravellerNotFoundExceptionMapperTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-4417-Q";
    private static final String TRAVELLER_NOT_FOUND_ERROR = "TRAVELLER_NOT_FOUND";
    private static final String EXPECTED_DESCRIPTION = "traveller with existence number EX-4417-Q not found";
    private static final TravellerNotFoundException AN_EXCEPTION = new TravellerNotFoundException(
            AN_EXISTENCE_NUMBER);

    private final TravellerNotFoundExceptionMapper mapper = new TravellerNotFoundExceptionMapper();

    @Test
    void whenMappingException_thenResponseIsNotFound() {
        Response response = mapper.toResponse(AN_EXCEPTION);

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
    }

    @Test
    void whenMappingException_thenBodyCarriesErrorAndDescription() {
        Response response = mapper.toResponse(AN_EXCEPTION);

        ExceptionResponse body = (ExceptionResponse) response.getEntity();
        assertEquals(TRAVELLER_NOT_FOUND_ERROR, body.error);
        assertEquals(EXPECTED_DESCRIPTION, body.description);
    }
}
