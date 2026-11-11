package ca.ulaval.glo4002.consulate.interfaces.rest.mappers.exceptions;

import ca.ulaval.glo4002.consulate.domain.files.PassageFileNotFoundException;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.ExceptionResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class PassageFileNotFoundExceptionMapper implements ExceptionMapper<PassageFileNotFoundException> {

    private static final String FILE_NOT_FOUND = "FILE_NOT_FOUND";

    @Override
    public Response toResponse(PassageFileNotFoundException exception) {
        return Response.status(Response.Status.NOT_FOUND)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(new ExceptionResponse(FILE_NOT_FOUND, exception.getMessage()))
                .build();
    }
}
