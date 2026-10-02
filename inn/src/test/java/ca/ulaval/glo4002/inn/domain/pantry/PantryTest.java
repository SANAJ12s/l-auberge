package ca.ulaval.glo4002.inn.domain.pantry;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class PantryTest {

    private static final FoodType A_FOOD_TYPE = FoodType.MEAT;
    private static final int A_QUANTITY = 20;
    private static final int A_NIGHT_ORDERED = 67;
    private static final int A_DELIVERY_NIGHT = 256;
    private static final int A_NIGHT_BEFORE_DELIVERY = A_DELIVERY_NIGHT - 1;
    private static final ProcessedOrder PROCESSED_ORDER = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY, A_NIGHT_ORDERED,
            A_DELIVERY_NIGHT);

    private static final int PLANT_MAX_CAPACITY = 40;
    private static final int MEAT_MAX_CAPACITY = 30;
    private static final int MINERAL_MAX_CAPACITY = 100;
    private static final int PLANT_RESERVE = 0;
    private static final int MEAT_RESERVE = 1;
    private static final int MINERAL_RESERVE = 2;

    private final Pantry pantry = new Pantry();

    @Test
    void whenOrderIsPlaced_OrderIsSaved() {
        pantry.addOrder(PROCESSED_ORDER);

        Assertions.assertEquals(PROCESSED_ORDER, pantry.getOrders().getFirst());
    }

    @Test
    void givenOrdersWithDifferentDeliveryNights_WhenGettingOrders_OrdersAreSortedByDeliveryNightThenExecution() {
        ProcessedOrder lateOrder = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY, A_NIGHT_ORDERED, A_DELIVERY_NIGHT);
        ProcessedOrder earlyOrder = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY, A_NIGHT_ORDERED,
                A_NIGHT_BEFORE_DELIVERY);
        ProcessedOrder otherEarlyOrder = new ProcessedOrder(FoodType.PLANT, A_QUANTITY, A_NIGHT_ORDERED,
                A_NIGHT_BEFORE_DELIVERY);
        pantry.addOrder(lateOrder);
        pantry.addOrder(earlyOrder);
        pantry.addOrder(otherEarlyOrder);

        Assertions.assertEquals(List.of(earlyOrder, otherEarlyOrder, lateOrder), pantry.getOrders());
    }

    @Test
    void whenPantryIsCreated_ItHasThreeEmptyReservesInOrder() {
        List<FoodReserve> reserves = pantry.getFoodReserves();

        Assertions.assertEquals(List.of(FoodType.PLANT, FoodType.MEAT, FoodType.MINERAL),
                reserves.stream().map(FoodReserve::getFoodType).toList());
        Assertions.assertTrue(reserves.stream().allMatch(reserve -> reserve.stockedQuantity() == 0));
    }

    @Test
    void whenPantryIsCreated_ReservesHaveTheirMaxCapacity() {
        Assertions.assertEquals(PLANT_MAX_CAPACITY, pantry.getFoodReserves().get(PLANT_RESERVE).getMaxCapacity());
        Assertions.assertEquals(MEAT_MAX_CAPACITY, pantry.getFoodReserves().get(MEAT_RESERVE).getMaxCapacity());
        Assertions.assertEquals(MINERAL_MAX_CAPACITY, pantry.getFoodReserves().get(MINERAL_RESERVE).getMaxCapacity());
    }

    @Test
    void givenDeliveryNight_WhenStockingDeliveries_OrderIsStockedInItsReserve() {
        pantry.addOrder(PROCESSED_ORDER);

        pantry.stockDeliveries(A_DELIVERY_NIGHT);

        Shipment shipment = pantry.getFoodReserves().get(MEAT_RESERVE).getShipments().getFirst();
        Assertions.assertEquals(A_QUANTITY, shipment.getQuantity());
        Assertions.assertEquals(A_DELIVERY_NIGHT, shipment.getStockedAtNight());
    }

    @Test
    void givenDeliveryNight_WhenStockingDeliveries_OrderIsNoLongerOnTheWay() {
        pantry.addOrder(PROCESSED_ORDER);

        pantry.stockDeliveries(A_DELIVERY_NIGHT);

        Assertions.assertTrue(pantry.getOrders().isEmpty());
    }

    @Test
    void givenNightBeforeDelivery_WhenStockingDeliveries_OrderIsStillOnTheWay() {
        pantry.addOrder(PROCESSED_ORDER);

        pantry.stockDeliveries(A_NIGHT_BEFORE_DELIVERY);

        Assertions.assertEquals(List.of(PROCESSED_ORDER), pantry.getOrders());
        Assertions.assertEquals(0, pantry.getFoodReserves().get(MEAT_RESERVE).stockedQuantity());
    }

    @Test
    void givenReserveFullOfExpiringPortions_WhenStockingThenDiscarding_DeliveryOverflowsAndPortionsAreDiscarded() {
        int stockedNight = 1;
        int expirationNight = stockedNight + FoodType.PLANT.getShelfLifeInNights();
        int lateQuantity = 10;
        pantry.addOrder(new ProcessedOrder(FoodType.PLANT, PLANT_MAX_CAPACITY, stockedNight, stockedNight));
        pantry.addOrder(new ProcessedOrder(FoodType.PLANT, lateQuantity, stockedNight, expirationNight));
        pantry.stockDeliveries(stockedNight);

        pantry.stockDeliveries(expirationNight);
        pantry.discardExpired(expirationNight);

        FoodReserve plantReserve = pantry.getFoodReserves().get(PLANT_RESERVE);
        Assertions.assertEquals(lateQuantity, plantReserve.getTotalOverflowed());
        Assertions.assertEquals(PLANT_MAX_CAPACITY, plantReserve.getTotalDiscarded());
        Assertions.assertEquals(0, plantReserve.stockedQuantity());
    }
}
