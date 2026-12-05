package ca.ulaval.glo4002.consulate.interfaces.rest.mappers.exceptions;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.files.PassageFileNotFoundException;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.ExceptionResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PassageFileNotFoundExceptionMapperTest {

    private static final String FILE_NOT_FOUND_ERROR = "FILE_NOT_FOUND";
    private static final String EXPECTED_DESCRIPTION = "file does not exist";
    private static final PassageFileNotFoundException AN_EXCEPTION = new PassageFileNotFoundException(
            EXPECTED_DESCRIPTION);

    private final PassageFileNotFoundExceptionMapper mapper = new PassageFileNotFoundExceptionMapper();

    @Test
    void whenMappingException_thenResponseIsNotFound() {
        Response response = mapper.toResponse(AN_EXCEPTION);

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
    }

    @Test
    void whenMappingException_thenResponseHasJsonContentType() {
        Response response = mapper.toResponse(AN_EXCEPTION);

        assertEquals(MediaType.APPLICATION_JSON_TYPE, response.getMediaType());
    }

    @Test
    void whenMappingException_thenBodyCarriesErrorAndDescription() {
        Response response = mapper.toResponse(AN_EXCEPTION);

        ExceptionResponse body = (ExceptionResponse) response.getEntity();
        assertEquals(FILE_NOT_FOUND_ERROR, body.error);
        assertEquals(EXPECTED_DESCRIPTION, body.description);
    }
}
