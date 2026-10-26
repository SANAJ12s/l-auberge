package ca.ulaval.glo4002.consulate.interfaces.rest.mappers.exceptions;

import ca.ulaval.glo4002.consulate.domain.NightOutOfOrderException;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.ExceptionResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class NightOutOfOrderExceptionMapper implements ExceptionMapper<NightOutOfOrderException> {

    private static final String NIGHT_OUT_OF_ORDER = "NIGHT_OUT_OF_ORDER";

    @Override
    public Response toResponse(NightOutOfOrderException exception) {
        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(new ExceptionResponse(NIGHT_OUT_OF_ORDER, exception.getMessage()))
                .build();
    }
}
