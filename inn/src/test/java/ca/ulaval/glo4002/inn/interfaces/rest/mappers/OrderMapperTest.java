
package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.actions.PlaceOrderAction;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.OrderRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.pantry.OrderResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderMapperTest {

    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int A_QUANTITY = 10;
    private static final int AN_ORDERED_AT_NIGHT = 2;
    private static final int A_DELIVERY_NIGHT = 4;
    private static final int A_DELIVERY_DELAY = 2;
    private static final FoodType ANOTHER_FOOD_TYPE = FoodType.MEAT;
    private static final int ANOTHER_QUANTITY = 20;
    private static final int ANOTHER_ORDERED_AT_NIGHT = 1;
    private static final int ANOTHER_DELIVERY_NIGHT = 5;
    private static final ProcessedOrder AN_ORDER = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY, AN_ORDERED_AT_NIGHT,
            A_DELIVERY_NIGHT);
    private static final ProcessedOrder ANOTHER_ORDER = new ProcessedOrder(ANOTHER_FOOD_TYPE, ANOTHER_QUANTITY,
            ANOTHER_ORDERED_AT_NIGHT, ANOTHER_DELIVERY_NIGHT);
    private static final List<ProcessedOrder> ONE_ORDER_LIST = List.of(AN_ORDER);
    private static final List<ProcessedOrder> MULTIPLE_ORDER_LIST = List.of(AN_ORDER, ANOTHER_ORDER);

    private final OrderMapper mapper = new OrderMapper();

    @Test
    void whenMappingOrders_thenResponsesCarryOrderInformation() {
        List<OrderResponse> responses = mapper.toResponse(ONE_ORDER_LIST);

        assertEquals(1, responses.size());
        OrderResponse response = responses.get(0);

        assertEquals(A_FOOD_TYPE, response.foodType);
        assertEquals(A_QUANTITY, response.quantity);
        assertEquals(AN_ORDERED_AT_NIGHT, response.orderedAtNight);
        assertEquals(A_DELIVERY_NIGHT, response.deliveryNight);
    }

    @Test
    void whenMappingMultipleOrders_thenAllResponsesAreReturned() {
        List<OrderResponse> responses = mapper.toResponse(MULTIPLE_ORDER_LIST);

        assertEquals(2, responses.size());
        assertEquals(FoodType.PLANT, responses.get(0).foodType);
        assertEquals(FoodType.MEAT, responses.get(1).foodType);
    }

    @Test
    void whenMappingNoOrders_thenResponseIsEmpty() {
        List<OrderResponse> responses = mapper.toResponse(List.of());

        assertEquals(0, responses.size());
    }

    @Test
    void whenMappingOrderRequest_thenActionCarriesRequestInformation() {
        OrderRequest request = new OrderRequest(
                A_FOOD_TYPE.toString(),
                A_QUANTITY,
                A_DELIVERY_DELAY);

        PlaceOrderAction action = mapper.toAction(request);

        assertEquals(A_FOOD_TYPE, action.foodType());
        assertEquals(A_QUANTITY, action.quantity());
        assertEquals(A_DELIVERY_DELAY, action.deliveryDelay());
    }
}
