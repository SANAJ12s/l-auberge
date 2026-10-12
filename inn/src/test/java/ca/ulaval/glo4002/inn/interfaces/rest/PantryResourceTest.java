package ca.ulaval.glo4002.inn.interfaces.rest;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.pantry.PantryResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.PantryMapper;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PantryResourceTest {

    private static final PantryResponse A_PANTRY_RESPONSE = new PantryResponse(List.of());
    private static final Response OK_RESPONSE = Response.ok(A_PANTRY_RESPONSE).build();
    private static final Pantry A_PANTRY = new Pantry();

    @Mock
    private InnService service;
    @Mock
    private PantryMapper mapper;
    @InjectMocks
    private PantryResource resource;

    @Test
    void whenGetPantry_thenReturnsPantry() {
        when(service.getPantry()).thenReturn(A_PANTRY);
        when(mapper.toResponse(A_PANTRY)).thenReturn(A_PANTRY_RESPONSE);

        Response response = resource.getPantry();

        assertEquals(A_PANTRY_RESPONSE, response.getEntity());
    }

    @Test
    void whenGetPantry_thenReturnsOkStatus() {
        Response response = resource.getPantry();

        assertEquals(OK_RESPONSE.getStatus(), response.getStatus());
    }

}
