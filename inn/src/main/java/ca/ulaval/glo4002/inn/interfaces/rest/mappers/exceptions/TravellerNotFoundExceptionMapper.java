package ca.ulaval.glo4002.inn.interfaces.rest.mappers.exceptions;

import ca.ulaval.glo4002.inn.domain.travellers.exceptions.TravellerNotFoundException;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.ExceptionResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class TravellerNotFoundExceptionMapper implements ExceptionMapper<TravellerNotFoundException> {

    private static final String TRAVELLER_NOT_FOUND = "TRAVELLER_NOT_FOUND";

    @Override
    public Response toResponse(TravellerNotFoundException exception) {
        return Response.status(Status.NOT_FOUND)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(new ExceptionResponse(TRAVELLER_NOT_FOUND, exception.getMessage()))
                .build();
    }
}
