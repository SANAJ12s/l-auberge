package ca.ulaval.glo4002.inn.interfaces.rest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.InnStateResponse;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InnResourceTest {

    private static final int A_NIGHT = 5;

    @Mock
    private InnService service;
    @InjectMocks
    private InnResource resource;

    @Test
    void whenGetInnState_thenReturnsCurrentNight() {
        when(service.getInnState()).thenReturn(A_NIGHT);

        Response response = resource.getInnState();

        assertEquals(A_NIGHT, ((InnStateResponse) response.getEntity()).currentNight);
    }

    @Test
    void whenGetInnState_thenReturnsOkStatus() {
        Response response = resource.getInnState();

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }
}
