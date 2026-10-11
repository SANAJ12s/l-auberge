package ca.ulaval.glo4002.inn.interfaces.rest;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.exceptions.TravellerNotFoundException;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.StayMapper;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.TravellerMapper;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/travellers")
@Produces(MediaType.APPLICATION_JSON)
public class TravellerResource {

    private final InnService innService;
    private final TravellerMapper Travellermapper;
    private final StayMapper stayMapper;

    @Inject
    public TravellerResource(InnService innService, StayMapper stayMapper, TravellerMapper travellerMapper) {
        this.innService = innService;
        this.Travellermapper = travellerMapper;
        this.stayMapper = stayMapper;
    }

    @GET
    @Path("/{existenceNumber}")
    public Response getTravellerInformations(@PathParam("existenceNumber") String existenceNumber) {
        Traveller traveller = innService.getTraveller(existenceNumber);
        return Response.ok(Travellermapper.toResponse(traveller)).build();
    }
}
