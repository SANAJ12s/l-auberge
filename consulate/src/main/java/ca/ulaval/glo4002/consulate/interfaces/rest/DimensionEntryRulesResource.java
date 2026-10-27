package ca.ulaval.glo4002.consulate.interfaces.rest;

import ca.ulaval.glo4002.consulate.application.ConsulateService;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.request.EntryRulesRequest;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.EntryRulesMapper;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/dimensions/{dimension}/entry-rules")
@Produces(MediaType.APPLICATION_JSON)
public class DimensionEntryRulesResource {

    private final ConsulateService service;
    private final EntryRulesMapper mapper;

    @Inject
    public DimensionEntryRulesResource(ConsulateService service, EntryRulesMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    public Response submitRules(
            @PathParam("dimension") HomeDimension dimension,
            EntryRulesRequest request) {

        Lanes actualRules = service.getEffectiveRules().get(dimension);
        Lanes submittedRules = mapper.toDomain(request, actualRules);
        service.submitRules(dimension, submittedRules);

        return Response.accepted().build();
    }
}
