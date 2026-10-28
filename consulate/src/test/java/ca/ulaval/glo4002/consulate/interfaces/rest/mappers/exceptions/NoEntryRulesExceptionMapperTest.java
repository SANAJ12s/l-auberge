package ca.ulaval.glo4002.consulate.interfaces.rest.mappers.exceptions;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.NoEntryRulesException;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.ExceptionResponse;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NoEntryRulesExceptionMapperTest {

    private static final String NO_ENTRY_RULES_ERROR = "NO_ENTRY_RULES";
    private static final String EXPECTED_DESCRIPTION = "dimension SALARIA has no entry rules in effect";
    private static final NoEntryRulesException AN_EXCEPTION = new NoEntryRulesException(HomeDimension.SALARIA);

    private final NoEntryRulesExceptionMapper mapper = new NoEntryRulesExceptionMapper();

    @Test
    void whenMappingException_thenResponseIsNotFound() {
        Response response = mapper.toResponse(AN_EXCEPTION);

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
    }

    @Test
    void whenMappingException_thenBodyCarriesErrorAndDescription() {
        Response response = mapper.toResponse(AN_EXCEPTION);

        ExceptionResponse body = (ExceptionResponse) response.getEntity();
        assertEquals(NO_ENTRY_RULES_ERROR, body.error);
        assertEquals(EXPECTED_DESCRIPTION, body.description);
    }
}
