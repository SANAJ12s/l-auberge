package ca.ulaval.glo4002.inn.interfaces.rest;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.InnStateResponse;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/inn")
@Produces(MediaType.APPLICATION_JSON)
public class InnResource {

    private final InnService innService;

    @Inject
    public InnResource(InnService innService) {
        this.innService = innService;
    }

    @GET
    public Response getInnState() {
        int innState = innService.getInnState();
        return Response.ok(new InnStateResponse(innState)).build();
    }
}
