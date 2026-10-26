package ca.ulaval.glo4002.inn.interfaces.rest;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.application.FoodService;
import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.actions.PlaceOrderAction;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.OrderRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.pantry.OrderResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.OrderMapper;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderResourceTest {

    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int A_QUANTITY = 7;
    private static final int A_DELIVERY_DELAY = 3;
    private static final int A_ORDERED_AT_NIGHT = 34000;
    private static final int A_DELIVERY_NIGHT = 67;
    private static final OrderRequest AN_ORDER_REQUEST = new OrderRequest(A_FOOD_TYPE.toString(), A_QUANTITY,
            A_DELIVERY_DELAY);
    private static final PlaceOrderAction AN_ORDER_ACTION = new PlaceOrderAction(A_FOOD_TYPE, A_QUANTITY,
            A_DELIVERY_DELAY);
    private static final ProcessedOrder A_PROCESSED_ORDER = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY,
            A_ORDERED_AT_NIGHT, A_DELIVERY_NIGHT);
    private static final OrderResponse AN_ORDER_RESPONSE = new OrderResponse(A_FOOD_TYPE, A_QUANTITY,
            A_ORDERED_AT_NIGHT, A_DELIVERY_NIGHT);
    private static final List<OrderResponse> A_ORDER_RESPONSE_LIST = List.of(AN_ORDER_RESPONSE, AN_ORDER_RESPONSE);
    private static final Response OK_RESPONSE = Response.ok(A_ORDER_RESPONSE_LIST).build();

    @Mock
    private InnService service;
    @Mock
    private FoodService foodService;
    @Mock
    private OrderMapper mapper;
    @InjectMocks
    private OrderResource resource;

    @Test
    void whenPlaceOrder_thenInnProcessesOrder() {
        when(mapper.toAction(AN_ORDER_REQUEST)).thenReturn(AN_ORDER_ACTION);

        resource.placeOrder(AN_ORDER_REQUEST);

        verify(foodService).processOrder(AN_ORDER_ACTION);
    }

    @Test
    void whenPlaceOrder_thenReturnsAcceptedStatus() {
        when(mapper.toAction(AN_ORDER_REQUEST)).thenReturn(AN_ORDER_ACTION);

        Response response = resource.placeOrder(AN_ORDER_REQUEST);

        assertEquals(Response.Status.ACCEPTED.getStatusCode(), response.getStatus());
    }

    @Test
    void whenGetOrders_thenReturnsListOfOrders() {
        List<ProcessedOrder> orders = List.of(A_PROCESSED_ORDER);
        when(service.getOrders()).thenReturn(orders);
        when(mapper.toResponse(orders)).thenReturn(A_ORDER_RESPONSE_LIST);

        Response response = resource.getOrders();

        assertEquals(A_ORDER_RESPONSE_LIST, response.getEntity());
    }

    @Test
    void whenGetOrders_thenReturnsOkStatus() {
        Response response = resource.getOrders();

        assertEquals(OK_RESPONSE.getStatus(), response.getStatus());
    }

}
