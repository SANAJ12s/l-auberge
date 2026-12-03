package ca.ulaval.glo4002.inn.interfaces.rest;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.application.StaffService;
import ca.ulaval.glo4002.inn.domain.species.StaffSpecies;
import ca.ulaval.glo4002.inn.domain.staff.StaffMembers;
import ca.ulaval.glo4002.inn.domain.staff.actions.HireEmployeeAction;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.StaffRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.StaffResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.StaffMapper;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StaffMembersResourceTest {

    private static final String A_STAFF_NAME = "Ortie";
    private static final String A_SPECIES_NAME = "PLANTAGENET";
    private static final StaffRequest A_STAFF_REQUEST = new StaffRequest(A_STAFF_NAME, A_SPECIES_NAME);
    private static final List<StaffResponse> A_STAFF_RESPONSE = List.of(new StaffResponse(A_STAFF_NAME,
            A_SPECIES_NAME, 0, false, null, null));

    @Mock
    private StaffService staffService;
    @Mock
    private StaffMapper staffMapper;
    @Mock
    private StaffSpecies species;
    @InjectMocks
    private StaffResource resource;
    private HireEmployeeAction aHireAction;

    @BeforeEach
    void setUp() {
        aHireAction = new HireEmployeeAction(A_STAFF_NAME, species);
    }

    @Test
    void whenHireEmployee_thenReturnsAccepted() {
        Response response = resource.hireEmployee(A_STAFF_REQUEST);

        assertEquals(Response.Status.ACCEPTED.getStatusCode(), response.getStatus());
    }

    @Test
    void whenHireEmployee_thenActionFromTheMapperIsSentToTheService() {
        when(staffMapper.toAction(A_STAFF_REQUEST)).thenReturn(aHireAction);

        resource.hireEmployee(A_STAFF_REQUEST);

        verify(staffService).hire(aHireAction);
    }

    @Test
    void whenGetStaff_thenReturnsTheMappedStaff() {
        StaffMembers staffMembers = new StaffMembers();
        when(staffService.getStaff()).thenReturn(staffMembers);
        when(staffMapper.toResponse(staffMembers)).thenReturn(A_STAFF_RESPONSE);

        Response response = resource.getStaff();

        assertEquals(A_STAFF_RESPONSE, response.getEntity());
    }
}
