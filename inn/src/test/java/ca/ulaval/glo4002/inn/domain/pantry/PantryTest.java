package ca.ulaval.glo4002.inn.domain.pantry;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import ca.ulaval.glo4002.inn.domain.Inn;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class PantryTest {

    private static final FoodType A_FOOD_TYPE = FoodType.MEAT;
    private static final FoodType ANOTHER_FOOD_TYPE = FoodType.PLANT;
    private static final int A_QUANTITY = 20;
    private static final int A_NIGHT_ORDERED = 67;
    private static final int A_DELIVERY_NIGHT = 256;

    private static final ProcessedOrder PROCESSED_ORDER = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY, A_NIGHT_ORDERED,
            A_DELIVERY_NIGHT);
    private static final ProcessedOrder AN_ORDER_FOR_A_NIGHT = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY,
            A_NIGHT_ORDERED, A_DELIVERY_NIGHT);
    private static final ProcessedOrder AN_ORDER_FOR_THE_NIGHT_AFTER = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY,
            A_NIGHT_ORDERED, A_DELIVERY_NIGHT + 1);
    private static final ProcessedOrder ANOTHER_ORDER_FOR_THE_SAME_NIGHT = new ProcessedOrder(FoodType.PLANT,
            A_QUANTITY, A_NIGHT_ORDERED, A_DELIVERY_NIGHT);

    private static final int PLANT_MAX_CAPACITY = 40;
    private static final int MEAT_MAX_CAPACITY = 30;
    private static final int MINERAL_MAX_CAPACITY = 100;

    @Mock
    private FoodReserve aFoodReserve;
    @Mock
    private FoodReserve anotherFoodReserve;
    private Pantry pantry;

    @BeforeEach
    void setUp() {
        pantry = new Pantry(new EnumMap<>(Map.of(A_FOOD_TYPE, aFoodReserve, ANOTHER_FOOD_TYPE, anotherFoodReserve)));
    }

    @Test
    void whenOrderIsPlaced_OrderIsSaved() {
        pantry.addOrder(PROCESSED_ORDER);

        assertEquals(PROCESSED_ORDER, pantry.getOrders().getFirst());
    }

    @Test
    void givenOrdersWithDifferentDeliveryNights_WhenGettingOrders_OrdersAreSortedByDeliveryNight() {
        pantry.addOrder(AN_ORDER_FOR_THE_NIGHT_AFTER);
        pantry.addOrder(AN_ORDER_FOR_A_NIGHT);

        assertEquals(List.of(AN_ORDER_FOR_A_NIGHT, AN_ORDER_FOR_THE_NIGHT_AFTER), pantry.getOrders());
    }

    @Test
    void givenOrdersWithSameDeliveryNight_WhenGettingOrders_OrdersKeepTheirExecutionOrder() {
        pantry.addOrder(AN_ORDER_FOR_A_NIGHT);
        pantry.addOrder(ANOTHER_ORDER_FOR_THE_SAME_NIGHT);

        assertEquals(List.of(AN_ORDER_FOR_A_NIGHT, ANOTHER_ORDER_FOR_THE_SAME_NIGHT), pantry.getOrders());
    }

    @Test
    void whenPantryIsCreated_ItHasAReserveForEachFoodTypeInOrder() {
        Pantry defaultPantry = new Pantry();

        Map<FoodType, FoodReserve> reserves = defaultPantry.getFoodReserves();

        assertEquals(List.of(FoodType.PLANT, FoodType.MEAT, FoodType.MINERAL), List.copyOf(reserves.keySet()));
    }

    @Test
    void whenPantryIsCreated_ReservesHaveTheirMaxCapacity() {
        Pantry defaultPantry = new Pantry();

        assertEquals(PLANT_MAX_CAPACITY, defaultPantry.getFoodReserves().get(FoodType.PLANT).getMaxCapacity());
        assertEquals(MEAT_MAX_CAPACITY, defaultPantry.getFoodReserves().get(FoodType.MEAT).getMaxCapacity());
        assertEquals(MINERAL_MAX_CAPACITY, defaultPantry.getFoodReserves().get(FoodType.MINERAL).getMaxCapacity());
    }

    @Test
    void givenDeliveryNight_WhenStockingDeliveries_OrderIsStockedInTheReserveOfItsFoodType() {
        pantry.addOrder(PROCESSED_ORDER);

        pantry.stockDeliveries(PROCESSED_ORDER.deliveryNight());

        verify(aFoodReserve).stock(PROCESSED_ORDER.quantity(), PROCESSED_ORDER.deliveryNight());
        verify(anotherFoodReserve, never()).stock(anyInt(), anyInt());
    }

    @Test
    void givenDeliveryNight_WhenStockingDeliveries_OrderIsNoLongerOnTheWay() {
        pantry.addOrder(PROCESSED_ORDER);

        pantry.stockDeliveries(PROCESSED_ORDER.deliveryNight());

        assertTrue(pantry.getOrders().isEmpty());
    }

    @Test
    void givenOrdersForDifferentNights_WhenStockingDeliveries_OnlyTonightsOrderLeavesTheWay() {
        pantry.addOrder(AN_ORDER_FOR_A_NIGHT);
        pantry.addOrder(AN_ORDER_FOR_THE_NIGHT_AFTER);

        pantry.stockDeliveries(AN_ORDER_FOR_A_NIGHT.deliveryNight());

        assertEquals(List.of(AN_ORDER_FOR_THE_NIGHT_AFTER), pantry.getOrders());
    }

    @Test
    void givenNightBeforeDelivery_WhenStockingDeliveries_OrderIsStillOnTheWay() {
        pantry.addOrder(PROCESSED_ORDER);

        pantry.stockDeliveries(PROCESSED_ORDER.deliveryNight() - 1);

        assertEquals(List.of(PROCESSED_ORDER), pantry.getOrders());
    }

    @Test
    void givenNightBeforeDelivery_WhenStockingDeliveries_NothingIsStocked() {
        pantry.addOrder(PROCESSED_ORDER);

        pantry.stockDeliveries(PROCESSED_ORDER.deliveryNight() - 1);

        verify(aFoodReserve, never()).stock(anyInt(), anyInt());
    }

    @Test
    void whenDiscardingExpired_EveryReserveDiscardsItsExpiredFood() {
        pantry.discardExpired(A_DELIVERY_NIGHT);

        verify(aFoodReserve).discardExpired(A_DELIVERY_NIGHT);
        verify(anotherFoodReserve).discardExpired(A_DELIVERY_NIGHT);
    }
}
