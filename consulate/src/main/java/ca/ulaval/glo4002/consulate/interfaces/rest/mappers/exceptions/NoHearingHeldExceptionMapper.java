package ca.ulaval.glo4002.consulate.interfaces.rest.mappers.exceptions;

import ca.ulaval.glo4002.consulate.domain.hearing.NoHearingHeldException;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.ExceptionResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class NoHearingHeldExceptionMapper implements ExceptionMapper<NoHearingHeldException> {

    private static final String NO_HEARING_HELD = "NO_HEARING_HELD";

    @Override
    public Response toResponse(NoHearingHeldException exception) {
        return Response.status(Response.Status.NOT_FOUND)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(new ExceptionResponse(NO_HEARING_HELD, exception.getMessage()))
                .build();
    }
}
