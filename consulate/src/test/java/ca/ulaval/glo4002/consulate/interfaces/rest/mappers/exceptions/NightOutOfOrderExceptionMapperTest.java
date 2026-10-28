package ca.ulaval.glo4002.consulate.interfaces.rest.mappers.exceptions;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.NightOutOfOrderException;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.ExceptionResponse;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NightOutOfOrderExceptionMapperTest {

    private static final int AN_EARLIER_NIGHT = 4;
    private static final int A_LAST_RECEIVED_NIGHT = 7;
    private static final String NIGHT_OUT_OF_ORDER_ERROR = "NIGHT_OUT_OF_ORDER";
    private static final String EXPECTED_DESCRIPTION = "night 4 is not after last received night 7";
    private static final NightOutOfOrderException AN_EXCEPTION = new NightOutOfOrderException(AN_EARLIER_NIGHT,
            A_LAST_RECEIVED_NIGHT);

    private final NightOutOfOrderExceptionMapper mapper = new NightOutOfOrderExceptionMapper();

    @Test
    void whenMappingException_thenResponseIsBadRequest() {
        Response response = mapper.toResponse(AN_EXCEPTION);

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
    }

    @Test
    void whenMappingException_thenBodyCarriesErrorAndDescription() {
        Response response = mapper.toResponse(AN_EXCEPTION);

        ExceptionResponse body = (ExceptionResponse) response.getEntity();
        assertEquals(NIGHT_OUT_OF_ORDER_ERROR, body.error);
        assertEquals(EXPECTED_DESCRIPTION, body.description);
    }
}
