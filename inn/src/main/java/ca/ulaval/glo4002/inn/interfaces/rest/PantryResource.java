package ca.ulaval.glo4002.inn.interfaces.rest;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.PantryMapper;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/pantry")
@Produces(MediaType.APPLICATION_JSON)
public class PantryResource {

    private final InnService innService;
    private final PantryMapper mapper;

    @Inject
    public PantryResource(InnService innService, PantryMapper mapper) {
        this.innService = innService;
        this.mapper = mapper;
    }

    @GET
    public Response getPantry() {
        Pantry pantry = innService.getPantry();
        return Response.ok(mapper.toResponse(pantry)).build();
    }
}
