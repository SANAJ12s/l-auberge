package ca.ulaval.glo4002.inn.interfaces.rest;

import java.util.List;

import ca.ulaval.glo4002.inn.application.FoodService;
import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.pantry.actions.CancelSubscriptionAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.SubscribeAction;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.SubscriptionRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.SubscriptionMapper;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/subscriptions")
public class SubscriptionResource {

    private final InnService innService;
    private final SubscriptionMapper mapper;
    private final FoodService foodService;

    @Inject
    public SubscriptionResource(InnService innService, FoodService foodService, SubscriptionMapper mapper) {
        this.innService = innService;
        this.foodService = foodService;
        this.mapper = mapper;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response subscribe(SubscriptionRequest request) {
        SubscribeAction action = mapper.toAction(request);
        foodService.createSubscription(action);
        return Response.accepted().build();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSubscriptions() {
        List<Subscription> subscriptions = innService.getSubscriptions();
        return Response.ok(mapper.toResponse(subscriptions)).build();
    }

    @DELETE
    @Path("/{subscriptionName}")
    public Response cancelSubscription(@PathParam("subscriptionName") String subscriptionName) {
        CancelSubscriptionAction action = mapper.toAction(subscriptionName);
        foodService.cancelSubscription(action);
        return Response.accepted().build();
    }
}
