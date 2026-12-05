package ca.ulaval.glo4002.inn.interfaces.rest;

import ca.ulaval.glo4002.inn.application.StaffService;
import ca.ulaval.glo4002.inn.domain.staff.StaffMembers;
import ca.ulaval.glo4002.inn.domain.staff.actions.HireEmployeeAction;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.StaffRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.StaffMapper;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/staff")
@Consumes(MediaType.APPLICATION_JSON)
public class StaffResource {

    private final StaffService staffService;
    private final StaffMapper staffMapper;

    @Inject
    public StaffResource(StaffService staffService, StaffMapper staffMapper) {
        this.staffService = staffService;
        this.staffMapper = staffMapper;
    }

    @POST
    public Response hireEmployee(StaffRequest staffRequest) {
        HireEmployeeAction hireAction = staffMapper.toAction(staffRequest);
        staffService.hire(hireAction);
        return Response.accepted().build();
    }

    @GET
    public Response getStaff() {
        StaffMembers staffMembers = staffService.getStaffMembers();
        return Response.ok(staffMapper.toResponse(staffMembers)).build();
    }
}
