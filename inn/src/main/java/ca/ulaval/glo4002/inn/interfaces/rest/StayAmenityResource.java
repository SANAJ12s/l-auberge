package ca.ulaval.glo4002.inn.interfaces.rest;

import ca.ulaval.glo4002.inn.application.AmenityService;
import ca.ulaval.glo4002.inn.domain.travellers.actions.SubscribeAmenityAction;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.AmenityRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.AmenityMapper;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/stays/{existenceNumber}/amenities")
@Consumes(MediaType.APPLICATION_JSON)
public class StayAmenityResource {

    private final AmenityService amenityService;
    private final AmenityMapper amenityMapper;

    @Inject
    public StayAmenityResource(AmenityService amenityService, AmenityMapper amenityMapper) {
        this.amenityService = amenityService;
        this.amenityMapper = amenityMapper;
    }

    @POST
    public Response subscribeAmenity(@PathParam("existenceNumber") String existenceNumber,
            AmenityRequest amenityRequest) {
        SubscribeAmenityAction subscribeAmenityAction = amenityMapper.toAction(existenceNumber, amenityRequest);
        amenityService.subscribeAmenity(subscribeAmenityAction);
        return Response.accepted().build();
    }
}
