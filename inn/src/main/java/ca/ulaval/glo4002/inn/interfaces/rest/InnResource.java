package ca.ulaval.glo4002.inn.interfaces.rest;

import java.util.List;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.travellers.TransformationSummary;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.InnStateResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.TravellerMapper;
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
    private final TravellerMapper travellerMapper;

    @Inject
    public InnResource(InnService innService, TravellerMapper travellerMapper) {
        this.innService = innService;
        this.travellerMapper = travellerMapper;
    }

    @GET
    public Response getInnState() {
        int innState = innService.getInnState();
        return Response.ok(new InnStateResponse(innState)).build();
    }

    @GET
    @Path("/travellers")
    public Response getPresentTravellers() {
        List<Traveller> presentTravellers = innService.getPresentTravellers();
        TransformationSummary metamorphoses = innService.getMetamorphoses();
        return Response.ok(travellerMapper.toPresentResponse(presentTravellers, metamorphoses)).build();
    }
}
