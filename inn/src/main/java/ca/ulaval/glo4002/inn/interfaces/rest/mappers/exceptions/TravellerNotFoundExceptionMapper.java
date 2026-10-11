package ca.ulaval.glo4002.inn.interfaces.rest.mappers.exceptions;

import ca.ulaval.glo4002.inn.domain.travellers.exceptions.TravellerNotFoundException;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.ExceptionResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class TravellerNotFoundExceptionMapper implements ExceptionMapper<TravellerNotFoundException> {
    @Override
    public Response toResponse(TravellerNotFoundException e) {
        return Response.status(Response.Status.NOT_FOUND).entity(new ExceptionResponse(e.getMessage())).build();
    }
}
