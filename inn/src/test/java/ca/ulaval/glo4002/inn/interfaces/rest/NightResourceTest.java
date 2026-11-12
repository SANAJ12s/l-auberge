package ca.ulaval.glo4002.inn.interfaces.rest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummary;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingPolicyTypes;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.StaffingPolicyRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.LastNightResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.LastNightSummaryMapper;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NightResourceTest {

    private static final StaffingPolicyTypes A_STAFFING_POLICY = StaffingPolicyTypes.KITCHEN_FIRST;
    private static final StaffingPolicyRequest A_STAFFING_POLICY_REQUEST = new StaffingPolicyRequest(
            A_STAFFING_POLICY.toString());

    @Mock
    private InnService service;
    @Mock
    private LastNightSummaryMapper mapper;
    @Mock
    private LastNightSummary lastNight;
    @Mock
    private LastNightResponse lastNightResponse;
    @InjectMocks
    private NightResource resource;

    @Test
    void whenExecuteNight_thenServiceReceivesTheStaffingPolicy() {
        resource.executeNight(A_STAFFING_POLICY_REQUEST);

        verify(service).executeNight(A_STAFFING_POLICY);
    }

    @Test
    void whenExecuteNight_thenReturnsOkStatus() {
        Response response = resource.executeNight(A_STAFFING_POLICY_REQUEST);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    @Test
    void whenGetLastExecutedNight_thenReturnsOkStatus() {
        when(service.getLastNight()).thenReturn(lastNight);
        when(mapper.toResponse(lastNight)).thenReturn(lastNightResponse);

        Response response = resource.getLastExecutedNight();

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    @Test
    void whenGetLastExecutedNight_thenReturnsTheMappedLastNight() {
        when(service.getLastNight()).thenReturn(lastNight);
        when(mapper.toResponse(lastNight)).thenReturn(lastNightResponse);

        Response response = resource.getLastExecutedNight();

        assertSame(lastNightResponse, response.getEntity());
    }
}
