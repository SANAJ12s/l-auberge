package ca.ulaval.glo4002.inn.interfaces.rest;

import java.net.URI;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.SubscriptionRequest;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

@Path("/subscriptions")
public class SubscriptionResource {

    private final InnService innService;

    @Inject
    public SubscriptionResource(InnService innService, InnService innService1) {
        this.innService = innService;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response subscribe(@Context UriInfo uriInfo, SubscriptionRequest request) {
        innService.createSubscription(
                request.subscriptionName, FoodType.valueOf(request.foodType), request.quantity, request.period);

        URI location = uriInfo.getAbsolutePathBuilder().path(request.subscriptionName).build();
        return Response.created(location).build();
    }

    /*
     * @DELETE
     *
     * @Path("/{subscriptionName}") public Response
     * cancelSubscription(@PathParam("subscriptionName") String subscriptionName) {
     *
     * }
     *
     * @GET
     *
     * @Produces(MediaType.APPLICATION_JSON) public Response getSubscriptions() {
     *
     * }
     */

}
