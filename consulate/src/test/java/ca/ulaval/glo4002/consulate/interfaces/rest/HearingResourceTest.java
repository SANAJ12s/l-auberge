package ca.ulaval.glo4002.consulate.interfaces.rest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.consulate.application.ConsulateService;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.hearing.HearingResponse;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HearingResourceTest {

    private static final int A_HEARING_NUMBER = 1;

    @Mock
    private ConsulateService consulateService;

    @InjectMocks
    private HearingResource hearingResource;

    @Test
    void whenExecutingHearing_thenReturnsNormalStatus() {
        when(consulateService.executeHearing()).thenReturn(A_HEARING_NUMBER);

        Response response = hearingResource.executeHearing();

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    @Test
    void whenExecutingHearing_thenReturnsHearingNumber() {
        when(consulateService.executeHearing()).thenReturn(A_HEARING_NUMBER);

        Response response = hearingResource.executeHearing();

        HearingResponse hearingResponse = (HearingResponse) response.getEntity();

        assertEquals(A_HEARING_NUMBER, hearingResponse.number());
    }

    @Test
    void whenExecutingHearing_thenDelegatesToService() {
        when(consulateService.executeHearing()).thenReturn(A_HEARING_NUMBER);

        hearingResource.executeHearing();

        verify(consulateService).executeHearing();
    }
}
