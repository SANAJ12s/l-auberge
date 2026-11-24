package ca.ulaval.glo4002.inn.interfaces.rest;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenities;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.AmenityMapper;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

@Path("/amenities")
public class AmenityResource {

    private final InnService innService;
    private final AmenityMapper mapper;

    @Inject
    public AmenityResource(InnService innService, AmenityMapper mapper) {
        this.innService = innService;
        this.mapper = mapper;
    }

    @GET
    @Path("/rejections")
    public Response showRejectedAmenities() {
        RejectedAmenities rejectedAmenities = innService.getRejectedAmenities();
        return Response.ok(mapper.toResponse(rejectedAmenities)).build();
    }
}
