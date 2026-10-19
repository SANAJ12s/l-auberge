package ca.ulaval.glo4002.consulate.interfaces.rest.mappers.exceptions;

import ca.ulaval.glo4002.consulate.domain.dimensions.NoEntryRulesException;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.ExceptionResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class NoEntryRulesExceptionMapper implements ExceptionMapper<NoEntryRulesException> {

    private static final String NO_ENTRY_RULES = "NO_ENTRY_RULES";

    @Override
    public Response toResponse(NoEntryRulesException exception) {
        return Response.status(Status.NOT_FOUND)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(new ExceptionResponse(NO_ENTRY_RULES, exception.getMessage()))
                .build();
    }
}
