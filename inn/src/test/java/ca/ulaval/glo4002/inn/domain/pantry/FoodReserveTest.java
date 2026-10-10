package ca.ulaval.glo4002.inn.domain.pantry;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FoodReserveTest {

    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int A_MAX_CAPACITY = 40;
    private static final int A_QUANTITY = 12;
    private static final int A_STOCKED_NIGHT = 1;
    private static final int A_LATER_STOCKED_NIGHT = 2;
    private static final int A_SPACE_LEFT = 5;
    private static final int A_DELIVERY_LARGER_THAN_SPACE_LEFT = 10;
    private static final int LAST_SERVING_NIGHT = A_STOCKED_NIGHT + A_FOOD_TYPE.getShelfLifeInNights() - 1;
    private static final int EXPIRATION_NIGHT = A_STOCKED_NIGHT + A_FOOD_TYPE.getShelfLifeInNights();

    private final FoodReserve reserve = new FoodReserve(A_FOOD_TYPE, A_MAX_CAPACITY);

    @Test
    void givenEnoughSpace_whenStocking_thenShipmentIsCreatedWithQuantityAndNight() {
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);

        Shipment shipment = reserve.getShipments().getFirst();
        assertEquals(A_QUANTITY, shipment.getQuantity());
        assertEquals(A_STOCKED_NIGHT, shipment.getStockedAtNight());
    }

    @Test
    void givenEnoughSpace_whenStocking_thenStockedQuantityIncreasesWithoutOverflow() {
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);

        assertEquals(A_QUANTITY, reserve.getStockedQuantity());
        assertEquals(0, reserve.getTotalOverflowed());
    }

    @Test
    void givenNotEnoughSpace_whenStocking_thenOnlyWhatFitsIsStocked() {
        reserve.stock(A_MAX_CAPACITY - A_SPACE_LEFT, A_STOCKED_NIGHT);

        reserve.stock(A_DELIVERY_LARGER_THAN_SPACE_LEFT, A_LATER_STOCKED_NIGHT);

        assertEquals(A_SPACE_LEFT, reserve.getShipments().getLast().getQuantity());
        assertEquals(A_MAX_CAPACITY, reserve.getStockedQuantity());
    }

    @Test
    void givenNotEnoughSpace_whenStocking_thenRestIsCountedAsOverflowed() {
        reserve.stock(A_MAX_CAPACITY - A_SPACE_LEFT, A_STOCKED_NIGHT);

        reserve.stock(A_DELIVERY_LARGER_THAN_SPACE_LEFT, A_LATER_STOCKED_NIGHT);

        assertEquals(A_DELIVERY_LARGER_THAN_SPACE_LEFT - A_SPACE_LEFT, reserve.getTotalOverflowed());
    }

    @Test
    void givenLastServingNight_whenDiscardingExpired_thenNothingIsDiscarded() {
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);

        reserve.discardExpired(LAST_SERVING_NIGHT);

        assertEquals(A_QUANTITY, reserve.getStockedQuantity());
        assertEquals(0, reserve.getTotalDiscarded());
    }

    @Test
    void givenExpirationNight_whenDiscardingExpired_thenStockDecreasesAndLossIsCounted() {
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);

        reserve.discardExpired(EXPIRATION_NIGHT);

        assertEquals(0, reserve.getStockedQuantity());
        assertEquals(A_QUANTITY, reserve.getTotalDiscarded());
    }

    @Test
    void givenExpirationNight_whenDiscardingExpired_thenShipmentRecordsItsDiscardNight() {
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);

        reserve.discardExpired(EXPIRATION_NIGHT);

        assertEquals(EXPIRATION_NIGHT, reserve.getShipments().getFirst().getDiscardedAtNight());
    }

    @Test
    void givenDiscardedShipment_whenStocking_thenFreedSpaceCanBeReused() {
        reserve.stock(A_MAX_CAPACITY, A_STOCKED_NIGHT);
        reserve.discardExpired(EXPIRATION_NIGHT);

        reserve.stock(A_QUANTITY, EXPIRATION_NIGHT + 1);

        assertEquals(0, reserve.getTotalOverflowed());
    }

    @Test
    void givenShipmentsOfDifferentNights_whenDiscardingExpired_thenOnlyExpiredShipmentIsDiscarded() {
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);
        reserve.stock(A_QUANTITY, A_LATER_STOCKED_NIGHT);

        reserve.discardExpired(EXPIRATION_NIGHT);

        assertEquals(A_QUANTITY, reserve.getStockedQuantity());
        assertEquals(A_QUANTITY, reserve.getTotalDiscarded());
    }

    @Test
    void givenReserveFullOfPortionsExpiringTonight_whenStocking_thenDeliveryOverflows() {
        reserve.stock(A_MAX_CAPACITY, A_STOCKED_NIGHT);

        reserve.stock(A_QUANTITY, EXPIRATION_NIGHT);

        assertEquals(A_QUANTITY, reserve.getTotalOverflowed());
    }
}
