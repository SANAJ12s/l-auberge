package ca.ulaval.glo4002.inn.domain.pantry;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServedMealTest {

    private static final int A_REQUIRED_QUANTITY = 2;
    private static final int LESS_THAN_REQUIRED = 1;
    private static final ServedPortion A_FULLY_SERVED_PORTION = new ServedPortion(FoodType.PLANT, A_REQUIRED_QUANTITY,
            A_REQUIRED_QUANTITY);
    private static final ServedPortion ANOTHER_FULLY_SERVED_PORTION = new ServedPortion(FoodType.MEAT,
            A_REQUIRED_QUANTITY, A_REQUIRED_QUANTITY);
    private static final ServedPortion A_SHORT_PORTION = new ServedPortion(FoodType.MEAT, A_REQUIRED_QUANTITY,
            LESS_THAN_REQUIRED);

    @Test
    void givenEveryPortionFullyServed_whenIsSatisfied_thenTrue() {
        ServedMeal servedMeal = new ServedMeal(List.of(A_FULLY_SERVED_PORTION, ANOTHER_FULLY_SERVED_PORTION));

        boolean satisfied = servedMeal.isSatisfied();

        assertTrue(satisfied);
    }

    @Test
    void givenOnePortionShort_whenIsSatisfied_thenFalse() {
        ServedMeal servedMeal = new ServedMeal(List.of(A_FULLY_SERVED_PORTION, A_SHORT_PORTION));

        boolean satisfied = servedMeal.isSatisfied();

        assertFalse(satisfied);
    }
}
