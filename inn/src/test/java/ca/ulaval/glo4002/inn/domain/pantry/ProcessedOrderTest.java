package ca.ulaval.glo4002.inn.domain.pantry;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProcessedOrderTest {

    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int A_QUANTITY = 12;
    private static final int NO_QUANTITY = 0;
    private static final int AN_ORDERED_AT_NIGHT = 3;
    private static final int A_DELIVERY_NIGHT = AN_ORDERED_AT_NIGHT + 2;
    private static final int THE_NIGHT_BEFORE_THE_ORDER = AN_ORDERED_AT_NIGHT - 1;

    @Test
    void whenCheckingValidity_thenWellFormedOrderIsValid() {
        ProcessedOrder order = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY, AN_ORDERED_AT_NIGHT, A_DELIVERY_NIGHT);

        assertTrue(order.isValid());
    }

    @Test
    void givenDeliveryTheSameNight_whenCheckingValidity_thenOrderIsValid() {
        ProcessedOrder order = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY, AN_ORDERED_AT_NIGHT, AN_ORDERED_AT_NIGHT);

        assertTrue(order.isValid());
    }

    @Test
    void givenInvalidFoodType_whenCheckingValidity_thenOrderIsInvalid() {
        ProcessedOrder order = new ProcessedOrder(FoodType.INVALID, A_QUANTITY, AN_ORDERED_AT_NIGHT, A_DELIVERY_NIGHT);

        assertFalse(order.isValid());
    }

    @Test
    void givenZeroQuantity_whenCheckingValidity_thenOrderIsInvalid() {
        ProcessedOrder order = new ProcessedOrder(A_FOOD_TYPE, NO_QUANTITY, AN_ORDERED_AT_NIGHT, A_DELIVERY_NIGHT);

        assertFalse(order.isValid());
    }

    @Test
    void givenDeliveryBeforeTheOrder_whenCheckingValidity_thenOrderIsInvalid() {
        ProcessedOrder order = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY, AN_ORDERED_AT_NIGHT,
                THE_NIGHT_BEFORE_THE_ORDER);

        assertFalse(order.isValid());
    }
}
