package ca.ulaval.glo4002.consulate.interfaces.rest;

import ca.ulaval.glo4002.consulate.application.ConsulateService;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.hearing.HearingResponse;
import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/hearings")
@Produces(MediaType.APPLICATION_JSON)
public class HearingResource {

    private final ConsulateService consulateService;

    @Inject
    public HearingResource(ConsulateService consulateService) {
        this.consulateService = consulateService;
    }

    @POST
    public Response executeHearing() {
        int hearingNumber = consulateService.executeHearing();
        HearingResponse hearingResponse = new HearingResponse(hearingNumber);
        return Response.ok(hearingResponse).build();
    }
}
