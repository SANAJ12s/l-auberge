package ca.ulaval.glo4002.inn.interfaces.rest;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayBreakdown;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.StayBreakdownMapper;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/stays/{existenceNumber}/breakdown")
@Produces(MediaType.APPLICATION_JSON)
public class StayBreakdownResource {

    private final InnService innService;
    private final StayBreakdownMapper stayBreakdownMapper;

    @Inject
    public StayBreakdownResource(InnService innService, StayBreakdownMapper stayBreakdownMapper) {
        this.innService = innService;
        this.stayBreakdownMapper = stayBreakdownMapper;
    }

    @GET
    public Response getStayBreakdown(@PathParam("existenceNumber") String existenceNumber) {
        StayBreakdown stayBreakdown = innService.getStayBreakdown(existenceNumber);
        return Response.ok(stayBreakdownMapper.toResponse(stayBreakdown)).build();
    }
}
