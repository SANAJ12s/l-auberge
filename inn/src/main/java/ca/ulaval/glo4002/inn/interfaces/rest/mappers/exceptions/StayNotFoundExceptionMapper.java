package ca.ulaval.glo4002.inn.interfaces.rest.mappers.exceptions;

import ca.ulaval.glo4002.inn.domain.travellers.exceptions.StayNotFoundException;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.ExceptionResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class StayNotFoundExceptionMapper implements ExceptionMapper<StayNotFoundException> {

    private static final String STAY_NOT_FOUND = "STAY_NOT_FOUND";

    @Override
    public Response toResponse(StayNotFoundException exception) {
        return Response.status(Status.NOT_FOUND)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(new ExceptionResponse(STAY_NOT_FOUND, exception.getMessage()))
                .build();
    }
}
