package ca.ulaval.glo4002.inn.interfaces.rest;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummary;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingPolicyTypes;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.StaffingPolicyRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.NightResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.LastNightSummaryMapper;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/nights")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class NightResource {

    private final InnService innService;
    private final LastNightSummaryMapper mapper;

    @Inject
    public NightResource(InnService innService, LastNightSummaryMapper mapper) {
        this.innService = innService;
        this.mapper = mapper;
    }

    @POST
    public Response executeNight(StaffingPolicyRequest policy) {
        int newCurrentNight = innService.executeNight(StaffingPolicyTypes.fromString(policy.staffingPolicy()));
        return Response.ok(new NightResponse(newCurrentNight)).build();
    }

    @GET
    @Path("/last")
    public Response getLastExecutedNight() {
        LastNightSummary lastNight = innService.getLastNight();
        return Response.ok(mapper.toResponse(lastNight)).build();
    }
}
