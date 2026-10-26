package ca.ulaval.glo4002.consulate.interfaces.rest;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.consulate.application.ConsulateService;
import ca.ulaval.glo4002.consulate.domain.hearing.HearingReport;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.hearing.HearingResponse;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.hearing.LastHearingResponse;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.HearingReportMapper;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HearingResourceTest {

    private static final int A_HEARING_NUMBER = 1;
    private static final HearingReport A_HEARING_REPORT = new HearingReport(A_HEARING_NUMBER, List.of(), List.of(),
            BigDecimal.ZERO);
    private static final LastHearingResponse A_LAST_HEARING_RESPONSE = new LastHearingResponse(A_HEARING_NUMBER,
            List.of(), List.of(), BigDecimal.ZERO);

    @Mock
    private ConsulateService consulateService;
    @Mock
    private HearingReportMapper hearingReportMapper;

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

    @Test
    void whenGettingLastHearingReport_thenReturnsOkWithMappedReport() {
        when(consulateService.getLastHearingReport()).thenReturn(A_HEARING_REPORT);
        when(hearingReportMapper.toResponse(A_HEARING_REPORT)).thenReturn(A_LAST_HEARING_RESPONSE);

        Response response = hearingResource.getLastHearingReport();

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertEquals(A_LAST_HEARING_RESPONSE, response.getEntity());
    }

    @Test
    void whenGettingLastHearingReport_thenDelegatesToServiceAndMapper() {
        when(consulateService.getLastHearingReport()).thenReturn(A_HEARING_REPORT);
        when(hearingReportMapper.toResponse(A_HEARING_REPORT)).thenReturn(A_LAST_HEARING_RESPONSE);

        hearingResource.getLastHearingReport();

        verify(consulateService).getLastHearingReport();
        verify(hearingReportMapper).toResponse(A_HEARING_REPORT);
    }
}
