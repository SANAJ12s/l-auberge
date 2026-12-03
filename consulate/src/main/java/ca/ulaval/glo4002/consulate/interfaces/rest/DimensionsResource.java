package ca.ulaval.glo4002.consulate.interfaces.rest;

import java.util.Map;

import ca.ulaval.glo4002.consulate.application.ConsulateService;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneStation;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.DimensionMapper;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/dimensions")
@Produces(MediaType.APPLICATION_JSON)
public class DimensionsResource {

    private final ConsulateService service;
    private final DimensionMapper mapper;

    @Inject
    public DimensionsResource(ConsulateService service, DimensionMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GET
    public Response getDimensionsLanes() {
        Map<HomeDimension, LaneStation> dimensions = service.getEffectiveRules();
        return Response.ok(mapper.toResponse(dimensions)).build();
    }
}
