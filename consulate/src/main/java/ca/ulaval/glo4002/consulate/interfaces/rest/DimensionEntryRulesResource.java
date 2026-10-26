package ca.ulaval.glo4002.consulate.interfaces.rest;

import ca.ulaval.glo4002.consulate.application.dimensions.DimensionEntryRulesService;
import ca.ulaval.glo4002.consulate.domain.dimensions.Dimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.request.EntryRulesRequest;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.EntryRulesResponse;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.EntryRulesMapper;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/dimensions/{dimension}/entry-rules")
@Produces(MediaType.APPLICATION_JSON)
public class DimensionEntryRulesResource {

    private final DimensionEntryRulesService service;
    private final EntryRulesMapper mapper;

    @Inject
    public DimensionEntryRulesResource(DimensionEntryRulesService service,  EntryRulesMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    public Response submitRules(
            @PathParam("dimension") Dimension dimension,
            EntryRulesRequest request) {

        Lanes rules = mapper.toDomain(request);

        service.submitRules(dimension, rules);

        return Response.accepted().build();
    }
}
