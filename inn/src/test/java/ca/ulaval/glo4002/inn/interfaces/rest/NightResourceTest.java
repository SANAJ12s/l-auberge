package ca.ulaval.glo4002.inn.interfaces.rest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.application.InnService;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NightResourceTest {

    @Mock
    private InnService service;
    @InjectMocks
    private NightResource resource;

    @Test
    void whenExecuteNight_thenIncrementsNightByOne() {
        resource.executeNight();

        verify(service).executeNight();
    }

    @Test
    void whenExecuteNight_thenReturnsOkStatus() {
        Response response = resource.executeNight();

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }
}
