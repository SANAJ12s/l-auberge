package ca.ulaval.glo4002.consulate.interfaces.rest;

import ca.ulaval.glo4002.consulate.application.dimensions.DimensionEntryRulesService;
import ca.ulaval.glo4002.consulate.domain.dimensions.Dimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.EntryRules;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.EntryRulesRequest;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.EntryRulesResponse;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;

@Path("/dimensions/{dimension}/entry-rules")
@Produces(MediaType.APPLICATION_JSON)
public class DimensionEntryRulesResource {

    private final DimensionEntryRulesService service;

    public DimensionEntryRulesResource(DimensionEntryRulesService service) {
        this.service = service;
    }

    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    public Response submitRules(
            @PathParam("dimension") Dimension dimension,
            EntryRulesRequest request) {

        EntryRules rules = new EntryRules(
                request.getEntryQuota(),
                request.getCrossingFee()
        );

        service.submitRules(dimension, rules);

        return Response.accepted().build();
    }

    @GET
    public Response getEffectiveRules(
            @PathParam("dimension") Dimension dimension) {

        return service.getEffectiveRules(dimension)
                .map(rules -> Response.ok(
                        new EntryRulesResponse(dimension, rules)
                ).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
                        .entity(Map.of(
                                "error", "NO_ENTRY_RULES",
                                "description",
                                "dimension " + dimension
                                        + " has no entry rules in effect"
                        ))
                        .build());
    }
}