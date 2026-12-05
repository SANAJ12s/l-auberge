package ca.ulaval.glo4002.inn.domain.pantry;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServedPortionTest {

    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int A_REQUIRED_QUANTITY = 3;
    private static final int LESS_THAN_REQUIRED = 2;

    @Test
    void givenAllRequiredQuantityReceived_whenIsSatisfied_thenTrue() {
        ServedPortion servedPortion = new ServedPortion(A_FOOD_TYPE, A_REQUIRED_QUANTITY, A_REQUIRED_QUANTITY);

        boolean satisfied = servedPortion.isSatisfied();

        assertTrue(satisfied);
    }

    @Test
    void givenLessThanRequiredReceived_whenIsSatisfied_thenFalse() {
        ServedPortion servedPortion = new ServedPortion(A_FOOD_TYPE, A_REQUIRED_QUANTITY, LESS_THAN_REQUIRED);

        boolean satisfied = servedPortion.isSatisfied();

        assertFalse(satisfied);
    }
}
