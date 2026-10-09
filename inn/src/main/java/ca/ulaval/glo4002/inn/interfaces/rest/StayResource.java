package ca.ulaval.glo4002.inn.interfaces.rest;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.actions.StayConfiguration;
import ca.ulaval.glo4002.inn.domain.travellers.actions.TravellerConfiguration;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.StayRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.StayMapper;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.TravellerMapper;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/stays")
@Consumes(MediaType.APPLICATION_JSON)
public class StayResource {
    private final InnService innService;
    private final StayMapper stayMapper;
    //pourquoi la gestion des travellers se fait en meme temps que l'ajout d'un stay 😭
    private final TravellerMapper travellerMapper;

    @Inject
    public StayResource(InnService innService,  StayMapper stayMapper, TravellerMapper travellerMapper) {
        this.innService =  innService;
        this.stayMapper = stayMapper;
        this.travellerMapper = travellerMapper;
    }

    @POST
    public Response bookStay(StayRequest stayRequest) {
        Stay stay = stayMapper.toDomain(stayRequest);
        Traveller traveller = travellerMapper.toDomain(stayRequest);

        StayConfiguration stayConfiguration = new StayConfiguration(stay);
        innService.configureStay(stayConfiguration);

        TravellerConfiguration travellerConfiguration = new TravellerConfiguration(traveller, stay);
        innService.addTraveller(travellerConfiguration);

        return Response.accepted().build();
    }
}
