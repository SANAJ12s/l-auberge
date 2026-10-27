package ca.ulaval.glo4002.consulate.interfaces.rest;

import ca.ulaval.glo4002.consulate.application.ConsulateService;
import ca.ulaval.glo4002.consulate.domain.ConsulateStatus;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.ConsulateStatusResponse;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/consulate")
@Produces(MediaType.APPLICATION_JSON)
public class ConsulateResource {

    private final ConsulateService consulateService;

    @Inject
    public ConsulateResource(ConsulateService consulateService) {
        this.consulateService = consulateService;
    }

    @GET
    public Response getStatus() {
        ConsulateStatus status = consulateService.getStatus();
        ConsulateStatusResponse response = new ConsulateStatusResponse(
                status.currentHearing(), status.lastReceivedNight(), status.lastReadNight());

        return Response.ok(response).build();
    }
}
