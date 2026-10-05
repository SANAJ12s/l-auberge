package ca.ulaval.glo4002.inn.interfaces.rest;

import java.net.URI;
import java.util.List;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.SubscriptionRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.SubscriptionMapper;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

@Path("/subscriptions")
public class SubscriptionResource {

    private final InnService innService;
    private final SubscriptionMapper mapper;

    @Inject
    public SubscriptionResource(InnService innService, SubscriptionMapper mapper) {
        this.innService = innService;
        this.mapper = mapper;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response subscribe(@Context UriInfo uriInfo, SubscriptionRequest request) {
        innService.createSubscription(
                request.subscriptionName, FoodType.valueOf(request.foodType), request.quantity, request.period);

        URI location = uriInfo.getAbsolutePathBuilder().path(request.subscriptionName).build();
        return Response.created(location).build();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSubscriptions() {
        List<Subscription> subscriptions = innService.getSubscriptions();
        return Response.ok(mapper.toResponse(subscriptions)).build();
    }

    @DELETE
    @Path("/{subscriptionName}")
    public Response cancelSubscription(
            @PathParam("subscriptionName") String subscriptionName) {
        innService.cancelSubscription(subscriptionName);

        return Response.accepted().build();
    }

}
