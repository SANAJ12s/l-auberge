package ca.ulaval.glo4002.inn.interfaces.rest;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.application.StaffService;
import ca.ulaval.glo4002.inn.domain.staff.Staff;
import ca.ulaval.glo4002.inn.domain.staff.actions.HireEmployeeAction;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.StaffRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.StaffResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.StaffMapper;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StaffResourceTest {

    private static final String A_STAFF_NAME = "Ortie";
    private static final Species A_SPECIES = Species.PLANTAGENET;
    private static final StaffRequest A_STAFF_REQUEST = new StaffRequest(A_STAFF_NAME, A_SPECIES.toString());
    private static final HireEmployeeAction A_HIRE_ACTION = new HireEmployeeAction(A_STAFF_NAME, A_SPECIES);
    private static final List<StaffResponse> A_STAFF_RESPONSE = List.of(new StaffResponse(A_STAFF_NAME,
            A_SPECIES.toString(), 0, false, null, null));

    @Mock
    private StaffService staffService;
    @Mock
    private StaffMapper staffMapper;
    @InjectMocks
    private StaffResource resource;

    @Test
    void whenHireEmployee_thenReturnsAccepted() {
        Response response = resource.hireEmployee(A_STAFF_REQUEST);

        assertEquals(Response.Status.ACCEPTED.getStatusCode(), response.getStatus());
    }

    @Test
    void whenHireEmployee_thenActionFromTheMapperIsSentToTheService() {
        when(staffMapper.toAction(A_STAFF_REQUEST)).thenReturn(A_HIRE_ACTION);

        resource.hireEmployee(A_STAFF_REQUEST);

        verify(staffService).hire(A_HIRE_ACTION);
    }

    @Test
    void whenGetStaff_thenReturnsTheMappedStaff() {
        Staff staff = new Staff();
        when(staffService.getStaff()).thenReturn(staff);
        when(staffMapper.toResponse(staff)).thenReturn(A_STAFF_RESPONSE);

        Response response = resource.getStaff();

        assertEquals(A_STAFF_RESPONSE, response.getEntity());
    }
}
