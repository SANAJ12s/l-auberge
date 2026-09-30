package ca.ulaval.glo4002.inn.domain.pantry;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class FoodReserveTest {

    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int A_MAX_CAPACITY = 40;
    private static final int A_QUANTITY = 12;
    private static final int A_STOCKED_NIGHT = 1;
    private static final int A_LATER_STOCKED_NIGHT = 2;
    private static final int LAST_SERVING_NIGHT = A_STOCKED_NIGHT + A_FOOD_TYPE.getShelfLifeInNights() - 1;
    private static final int EXPIRATION_NIGHT = A_STOCKED_NIGHT + A_FOOD_TYPE.getShelfLifeInNights();

    private final FoodReserve reserve = new FoodReserve(A_FOOD_TYPE, A_MAX_CAPACITY);

    @Test
    void whenReserveIsCreated_ReserveIsEmpty() {
        Assertions.assertEquals(0, reserve.stockedQuantity());
        Assertions.assertTrue(reserve.getShipments().isEmpty());
        Assertions.assertEquals(0, reserve.getTotalDiscarded());
        Assertions.assertEquals(0, reserve.getTotalOverflowed());
    }

    @Test
    void givenEnoughSpace_WhenStocking_ShipmentIsStocked() {
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);

        Shipment shipment = reserve.getShipments().getFirst();
        Assertions.assertEquals(A_QUANTITY, shipment.getQuantity());
        Assertions.assertEquals(A_STOCKED_NIGHT, shipment.getStockedAtNight());
        Assertions.assertEquals(A_QUANTITY, reserve.stockedQuantity());
        Assertions.assertEquals(0, reserve.getTotalOverflowed());
    }

    @Test
    void givenNotEnoughSpace_WhenStocking_OnlyWhatFitsIsStockedAndRestOverflows() {
        reserve.stock(A_MAX_CAPACITY - 5, A_STOCKED_NIGHT);

        reserve.stock(10, A_LATER_STOCKED_NIGHT);

        Assertions.assertEquals(5, reserve.getShipments().getLast().getQuantity());
        Assertions.assertEquals(A_MAX_CAPACITY, reserve.stockedQuantity());
        Assertions.assertEquals(5, reserve.getTotalOverflowed());
    }

    @Test
    void givenFullReserve_WhenStocking_NoShipmentIsAddedAndEverythingOverflows() {
        reserve.stock(A_MAX_CAPACITY, A_STOCKED_NIGHT);

        reserve.stock(A_QUANTITY, A_LATER_STOCKED_NIGHT);

        Assertions.assertEquals(1, reserve.getShipments().size());
        Assertions.assertEquals(A_QUANTITY, reserve.getTotalOverflowed());
    }

    @Test
    void givenLastServingNight_WhenDiscardingExpired_NothingIsDiscarded() {
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);

        reserve.discardExpired(LAST_SERVING_NIGHT);

        Assertions.assertEquals(A_QUANTITY, reserve.stockedQuantity());
        Assertions.assertEquals(0, reserve.getTotalDiscarded());
    }

    @Test
    void givenExpirationNight_WhenDiscardingExpired_ShipmentIsDiscarded() {
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);

        reserve.discardExpired(EXPIRATION_NIGHT);

        Assertions.assertEquals(0, reserve.stockedQuantity());
        Assertions.assertEquals(A_QUANTITY, reserve.getTotalDiscarded());
        Assertions.assertEquals(EXPIRATION_NIGHT, reserve.getShipments().getFirst().getDiscardedAtNight());
    }

    @Test
    void givenShipmentsOfDifferentNights_WhenDiscardingExpired_OnlyExpiredShipmentIsDiscarded() {
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);
        reserve.stock(A_QUANTITY, A_LATER_STOCKED_NIGHT);

        reserve.discardExpired(EXPIRATION_NIGHT);

        Assertions.assertEquals(A_QUANTITY, reserve.stockedQuantity());
        Assertions.assertEquals(A_QUANTITY, reserve.getTotalDiscarded());
    }

    @Test
    void givenReserveFullOfExpiringShipments_WhenStockingThenDiscarding_DeliveryOverflowsAndStockIsDiscarded() {
        reserve.stock(A_MAX_CAPACITY, A_STOCKED_NIGHT);

        reserve.stock(10, EXPIRATION_NIGHT);
        reserve.discardExpired(EXPIRATION_NIGHT);

        Assertions.assertEquals(10, reserve.getTotalOverflowed());
        Assertions.assertEquals(A_MAX_CAPACITY, reserve.getTotalDiscarded());
        Assertions.assertEquals(0, reserve.stockedQuantity());
    }
}
