package ca.ulaval.glo4002.inn.domain.pantry.kitchen;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.staff.Employee;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FoodReserveShiftTest {

    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int A_COOK_YIELD = 4;
    private static final int A_SERVED_QUANTITY = 3;
    private static final String A_KEEPER_NAME = "Ortie";

    private FoodReserveShift shift;

    @Mock
    private Employee cook;

    @BeforeEach
    void setUp() {
        shift = new FoodReserveShift();
    }

    @Test
    void givenACook_whenAddingCook_thenCookingCapacityIncreases() {
        when(cook.cookingYield(A_FOOD_TYPE)).thenReturn(A_COOK_YIELD);

        shift.addCook(cook, A_FOOD_TYPE);

        assertEquals(A_COOK_YIELD, shift.getCookingCapacity());
        assertEquals(A_COOK_YIELD, shift.getTotalCookingCapacity());
    }

    @Test
    void givenTwoCooks_whenAddingBoth_thenCookingCapacitiesAreAdded() {
        when(cook.cookingYield(A_FOOD_TYPE)).thenReturn(A_COOK_YIELD);

        shift.addCook(cook, A_FOOD_TYPE);
        shift.addCook(cook, A_FOOD_TYPE);

        assertEquals(A_COOK_YIELD * 2, shift.getCookingCapacity());
        assertEquals(A_COOK_YIELD * 2, shift.getTotalCookingCapacity());
    }

    @Test
    void givenFreshnessKeeper_whenAssigningKeeper_thenFoodIsKeptFresh() {
        shift.assignFreshnessKeeper(A_KEEPER_NAME);

        assertTrue(shift.isFoodKeptFresh());
        assertEquals(A_KEEPER_NAME, shift.getFreshnessKeeper());
    }

    @Test
    void givenACook_whenConsumingCapacity_thenServedQuantityIsWhatWasConsumed() {
        when(cook.cookingYield(A_FOOD_TYPE)).thenReturn(A_COOK_YIELD);
        shift.addCook(cook, A_FOOD_TYPE);

        shift.consumeCapacity(A_SERVED_QUANTITY);

        assertEquals(A_SERVED_QUANTITY, shift.getServedQuantity());
    }

    @Test
    void givenACopy_whenAddingACookToTheCopy_thenTheOriginalHasNoCook() {
        when(cook.cookingYield(A_FOOD_TYPE)).thenReturn(A_COOK_YIELD);
        FoodReserveShift copy = shift.copy();

        copy.addCook(cook, A_FOOD_TYPE);

        assertTrue(shift.getCooks().isEmpty());
    }
}
