package ca.ulaval.glo4002.inn.interfaces.rest.mappers.exceptions;

import ca.ulaval.glo4002.inn.domain.NoNightExecutedException;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.ExceptionResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class NoNightExecutedExceptionMapper implements ExceptionMapper<NoNightExecutedException> {

    private static final String NO_NIGHT_EXECUTED = "NO_NIGHT_EXECUTED";

    @Override
    public Response toResponse(NoNightExecutedException exception) {
        return Response.status(Response.Status.NOT_FOUND)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(new ExceptionResponse(NO_NIGHT_EXECUTED, exception.getMessage()))
                .build();
    }
}
