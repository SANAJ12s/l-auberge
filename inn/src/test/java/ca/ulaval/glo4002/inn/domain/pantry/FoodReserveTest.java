package ca.ulaval.glo4002.inn.domain.pantry;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.staff.Employee;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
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
    private static final int NIGHT_AFTER_EXPIRATION = EXPIRATION_NIGHT + 1;
    private static final int ANOTHER_QUANTITY = 7;
    private static final int A_COOK_YIELD = 4;
    private static final int TWO_COOKS_YIELD = A_COOK_YIELD + A_COOK_YIELD;
    private static final int A_NEED_WITHIN_A_COOK_YIELD = 2;
    private static final int A_NEED_ABOVE_A_COOK_YIELD = 6;
    private static final int NOTHING_SERVED = 0;
    private static final String A_KEEPER_NAME = "Ortie";

    private final FoodReserve reserve = new FoodReserve(A_FOOD_TYPE, A_MAX_CAPACITY);

    @Mock
    private Employee aCook;
    @Mock
    private Employee anotherCook;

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

    @Test
    void givenNoCook_whenSendFoodToOccupant_thenNothingIsServed() {
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);

        int served = reserve.sendFoodToOccupant(A_NEED_WITHIN_A_COOK_YIELD);

        assertEquals(NOTHING_SERVED, served);
    }

    @Test
    void givenACook_whenSendFoodToOccupant_thenServedQuantityIsCappedByCookingCapacity() {
        when(aCook.producedQuantity(A_FOOD_TYPE)).thenReturn(A_COOK_YIELD);
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);
        reserve.addCook(aCook);

        int served = reserve.sendFoodToOccupant(A_NEED_ABOVE_A_COOK_YIELD);

        assertEquals(A_COOK_YIELD, served);
    }

    @Test
    void givenCapacityUsedByAPreviousOccupant_whenSendFoodToOccupant_thenTheNextOccupantGetsNothing() {
        when(aCook.producedQuantity(A_FOOD_TYPE)).thenReturn(A_COOK_YIELD);
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);
        reserve.addCook(aCook);
        reserve.sendFoodToOccupant(A_COOK_YIELD);

        int served = reserve.sendFoodToOccupant(A_NEED_WITHIN_A_COOK_YIELD);

        assertEquals(NOTHING_SERVED, served);
    }

    @Test
    void givenCapacityBelowTheNeed_whenSendFoodToOccupant_thenTheShipmentLosesOnlyWhatWasServed() {
        when(aCook.producedQuantity(A_FOOD_TYPE)).thenReturn(A_COOK_YIELD);
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);
        reserve.addCook(aCook);

        reserve.sendFoodToOccupant(A_NEED_ABOVE_A_COOK_YIELD);

        assertEquals(A_QUANTITY - A_COOK_YIELD, reserve.getShipments().getFirst().getQuantity());
    }

    @Test
    void givenTwoCooks_whenSendFoodToOccupant_thenTheirCapacitiesAddUp() {
        when(aCook.producedQuantity(A_FOOD_TYPE)).thenReturn(A_COOK_YIELD);
        when(anotherCook.producedQuantity(A_FOOD_TYPE)).thenReturn(A_COOK_YIELD);
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);
        reserve.addCook(aCook);
        reserve.addCook(anotherCook);

        int served = reserve.sendFoodToOccupant(TWO_COOKS_YIELD);

        assertEquals(TWO_COOKS_YIELD, served);
    }

    @Test
    void givenCooksOfThePreviousNight_whenResetCooks_thenNothingCanBeServed() {
        when(aCook.producedQuantity(A_FOOD_TYPE)).thenReturn(A_COOK_YIELD);
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);
        reserve.addCook(aCook);

        reserve.resetCooks();

        assertEquals(NOTHING_SERVED, reserve.sendFoodToOccupant(A_NEED_WITHIN_A_COOK_YIELD));
    }

    @Test
    void givenAKeeper_whenDiscardingExpired_thenNothingIsDiscarded() {
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);
        reserve.keepFresh(A_KEEPER_NAME);

        reserve.discardExpired(EXPIRATION_NIGHT);

        assertEquals(A_QUANTITY, reserve.getStockedQuantity());
    }

    @Test
    void givenAKeeperTheNightBefore_whenDiscardingExpiredAfterReset_thenExpiredPortionsAreDiscarded() {
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);
        reserve.keepFresh(A_KEEPER_NAME);
        reserve.discardExpired(EXPIRATION_NIGHT);
        reserve.resetFreshness();

        reserve.discardExpired(NIGHT_AFTER_EXPIRATION);

        assertEquals(A_QUANTITY, reserve.getTotalDiscarded());
    }

    @Test
    void givenShipmentsOfDifferentNights_whenExpiringQuantityAt_thenOnlyPortionsExpiringTonightAreCounted() {
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);
        reserve.stock(ANOTHER_QUANTITY, A_LATER_STOCKED_NIGHT);

        int expiringQuantity = reserve.expiringQuantityAt(EXPIRATION_NIGHT);

        assertEquals(A_QUANTITY, expiringQuantity);
    }
}
