package ca.ulaval.glo4002.inn.domain.pantry;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.ActionContext;

public class PlacedOrderTest {

    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int A_QUANTITY = 12;
    private static final int A_DELIVERY_DELAY = 2;
    private static final int A_NIGHT = 5;
    private static final int A_NEGATIVE_QUANTITY = -3;
    private static final int A_NEGATIVE_DELIVERY_DELAY = -1;

    private final Pantry pantry = new Pantry();
    private final ActionContext context = new ActionContext(A_NIGHT, pantry);

    @Test
    void givenValidOrder_WhenExecuted_OrderIsAddedToPantryAtThatNight() {
        PlacedOrder order = new PlacedOrder(A_FOOD_TYPE, A_QUANTITY, A_DELIVERY_DELAY);

        order.execute(context);

        Assertions.assertEquals(
                List.of(new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY, A_NIGHT, A_NIGHT + A_DELIVERY_DELAY)),
                pantry.getOrders());
    }

    @Test
    void givenInvalidFoodType_WhenExecuted_OrderIsIgnored() {
        PlacedOrder order = new PlacedOrder(FoodType.INVALID, A_QUANTITY, A_DELIVERY_DELAY);

        order.execute(context);

        Assertions.assertTrue(pantry.getOrders().isEmpty());
    }

    @Test
    void givenZeroQuantity_WhenExecuted_OrderIsIgnored() {
        PlacedOrder order = new PlacedOrder(A_FOOD_TYPE, 0, A_DELIVERY_DELAY);

        order.execute(context);

        Assertions.assertTrue(pantry.getOrders().isEmpty());
    }

    @Test
    void givenNegativeQuantity_WhenExecuted_OrderIsIgnored() {
        PlacedOrder order = new PlacedOrder(A_FOOD_TYPE, A_NEGATIVE_QUANTITY, A_DELIVERY_DELAY);

        order.execute(context);

        Assertions.assertTrue(pantry.getOrders().isEmpty());
    }

    @Test
    void givenNegativeDeliveryDelay_WhenExecuted_OrderIsIgnored() {
        PlacedOrder order = new PlacedOrder(A_FOOD_TYPE, A_QUANTITY, A_NEGATIVE_DELIVERY_DELAY);

        order.execute(context);

        Assertions.assertTrue(pantry.getOrders().isEmpty());
    }
}
