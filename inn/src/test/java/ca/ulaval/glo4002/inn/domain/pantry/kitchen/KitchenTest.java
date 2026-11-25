package ca.ulaval.glo4002.inn.domain.pantry.kitchen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.staff.Employee;

@ExtendWith(MockitoExtension.class)
class KitchenTest {

    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int A_QUANTITY = 12;
    private static final int A_STOCKED_NIGHT = 1;
    private static final int A_COOK_YIELD = 4;
    private static final int EXPIRATION_NIGHT =
            A_STOCKED_NIGHT + A_FOOD_TYPE.getShelfLifeInNights();
    private static final String A_KEEPER_NAME = "Ortie";

    private FoodReserve reserve;
    private FoodReserveShift shift;
    private Kitchen kitchen;

    @Mock
    private Employee cook;

    @BeforeEach
    void setUp() {
        reserve = new FoodReserve(A_FOOD_TYPE);
        shift = new FoodReserveShift();
        kitchen = new Kitchen(A_FOOD_TYPE, reserve, shift);
    }

    @Test
    void givenNoCook_whenSendingFoodToOccupant_thenNothingIsServed() {
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);

        int served = kitchen.sendFoodToOccupant(A_QUANTITY);

        assertEquals(0, served);
    }

    @Test
    void givenOneCook_whenSendingMoreThanCookingCapacity_thenOnlyCookingCapacityIsServed() {
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);
        when(cook.cookingYield(A_FOOD_TYPE)).thenReturn(A_COOK_YIELD);
        shift.addCook(cook, A_FOOD_TYPE);

        int served = kitchen.sendFoodToOccupant(A_QUANTITY);

        assertEquals(A_COOK_YIELD, served);
    }

    @Test
    void givenFreshnessKeeper_whenDiscardingExpiredFood_thenFoodIsNotDiscarded() {
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);
        shift.assignFreshnessKeeper(A_KEEPER_NAME);

        kitchen.discardExpiredIfNotFresh(EXPIRATION_NIGHT);

        assertEquals(A_QUANTITY, reserve.getStockedQuantity());
    }

    @Test
    void givenNewShiftWithoutKeeper_whenDiscardingExpiredFood_thenFoodIsDiscarded() {
        reserve.stock(A_QUANTITY, A_STOCKED_NIGHT);
        shift.assignFreshnessKeeper(A_KEEPER_NAME);

        kitchen.startNewShift(0, java.util.List.of(), null);
        kitchen.discardExpiredIfNotFresh(EXPIRATION_NIGHT);

        assertEquals(0, reserve.getStockedQuantity());
    }
}