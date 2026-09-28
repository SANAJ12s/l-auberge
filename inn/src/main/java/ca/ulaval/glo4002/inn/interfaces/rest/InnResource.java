package ca.ulaval.glo4002.inn.interfaces.rest;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.application.dto.InnStateDto;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.InnStateResponse;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/inn")
@Produces(MediaType.APPLICATION_JSON)
public class InnResource {

    private final InnService innService;

    @Inject
    public InnResource(InnService innService) {
        this.innService = innService;
    }

    @GET
    public InnStateResponse getInnState() {
        InnStateDto innState = innService.getInnState();
        return new InnStateResponse(innState.currentNight());
    }
}
