package ca.ulaval.glo4002.inn.interfaces.rest;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.NightResponse;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/nights")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class NightResource {

    private final InnService innService;

    @Inject
    public NightResource(InnService innService) {
        this.innService = innService;
    }

    @POST
    public Response executeNight() {
        int newCurrentNight = innService.executeNight();
        return Response.ok(new NightResponse(newCurrentNight)).build();
    }

}
