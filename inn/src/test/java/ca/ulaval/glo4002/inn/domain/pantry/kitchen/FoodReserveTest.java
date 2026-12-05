package ca.ulaval.glo4002.inn.domain.pantry.kitchen;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FoodReserveTest {

    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int A_QUANTITY = 12;
    private static final int A_STOCKED_NIGHT = 1;
    private static final int EXPIRATION_NIGHT = A_STOCKED_NIGHT + A_FOOD_TYPE.getShelfLifeInNights();

    private FoodReserve reserve;

    @BeforeEach
    void setUp() {
        reserve = new FoodReserve(A_FOOD_TYPE);
    }

    @Test
    void givenEnoughSpace_whenStocking_thenStockedQuantityIncreases() {
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);

        assertEquals(A_QUANTITY, reserve.getStockedQuantity());
    }

    @Test
    void givenExpirationNight_whenDiscardingExpired_thenStockDecreases() {
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);

        reserve.discardExpiredFood(EXPIRATION_NIGHT, A_FOOD_TYPE);

        assertEquals(0, reserve.getStockedQuantity());
    }

    @Test
    void givenExpirationNight_whenDiscardingExpired_thenTotalDiscardedIncreases() {
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);

        reserve.discardExpiredFood(EXPIRATION_NIGHT, A_FOOD_TYPE);

        assertEquals(A_QUANTITY, reserve.getTotalDiscarded());
    }

    @Test
    void givenShipmentExpiringTonight_whenGettingExpiringQuantity_thenReturnsQuantity() {
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);

        assertEquals(A_QUANTITY, reserve.expiringQuantityAt(EXPIRATION_NIGHT, A_FOOD_TYPE));
    }

    @Test
    void givenACopy_whenTakingFromTheCopy_thenTheOriginalShipmentIsIntact() {
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);
        FoodReserve copy = reserve.copy();

        copy.takeFromShipments(A_QUANTITY);

        assertEquals(A_QUANTITY, reserve.getShipments().getFirst().getQuantity());
    }
}
