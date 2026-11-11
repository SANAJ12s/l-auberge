package ca.ulaval.glo4002.consulate.interfaces.rest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.consulate.application.ConsulateService;
import ca.ulaval.glo4002.consulate.domain.ConsulateStatus;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.ConsulateStatusResponse;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsulateResourceTest {

    private static final int A_CURRENT_HEARING = 3;
    private static final int A_LAST_RECEIVED_NIGHT = 12;
    private static final int A_LAST_READ_NIGHT = 7;
    private static final ConsulateStatus A_STATUS = new ConsulateStatus(A_CURRENT_HEARING, A_LAST_RECEIVED_NIGHT,
            A_LAST_READ_NIGHT);

    @Mock
    private ConsulateService consulateService;

    @InjectMocks
    private ConsulateResource consulateResource;

    @Test
    void whenGettingStatus_thenReturnsOkStatus() {
        when(consulateService.getStatus()).thenReturn(A_STATUS);

        Response response = consulateResource.getStatus();

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    @Test
    void whenGettingStatus_thenReturnsMappedConsulateStatus() {
        when(consulateService.getStatus()).thenReturn(A_STATUS);

        Response response = consulateResource.getStatus();

        assertEquals(new ConsulateStatusResponse(A_CURRENT_HEARING, A_LAST_RECEIVED_NIGHT, A_LAST_READ_NIGHT),
                response.getEntity());
    }
}
