package ca.ulaval.glo4002.inn.interfaces.rest;

import java.util.List;

import ca.ulaval.glo4002.inn.application.FoodService;
import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.actions.PlaceOrderAction;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.OrderRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.OrderMapper;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/orders")
public class OrderResource {

    private final InnService innService;
    private final OrderMapper mapper;
    private final FoodService foodService;

    @Inject
    public OrderResource(InnService innService, FoodService foodService, OrderMapper mapper) {
        this.innService = innService;
        this.foodService = foodService;
        this.mapper = mapper;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response placeOrder(OrderRequest request) {
        PlaceOrderAction order = mapper.toAction(request);
        foodService.processOrder(order);
        return Response.accepted().build();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getOrders() {
        List<ProcessedOrder> orders = innService.getOrders();
        return Response.ok(mapper.toResponse(orders)).build();
    }
}
