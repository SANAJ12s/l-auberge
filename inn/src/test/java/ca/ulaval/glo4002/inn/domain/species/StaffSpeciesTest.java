package ca.ulaval.glo4002.inn.domain.species;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StaffSpeciesTest {

    private static final Requirements ITS_REQUIREMENTS = new Requirements(Atmosphere.STANDARD, Gravity.NORMAL,
            Temperature.HOT);
    private static final Requirements OTHER_REQUIREMENTS = new Requirements(Atmosphere.HUMID, Gravity.LIGHT,
            Temperature.COLD);
    private static final FoodType A_FOOD_TYPE_IT_COOKS = FoodType.MEAT;
    private static final int ITS_YIELD_OF_THE_FOOD_TYPE_IT_COOKS = 10;
    private static final FoodType A_FOOD_TYPE_IT_CANNOT_COOK = FoodType.MINERAL;
    private static final int ITS_PLANT_YIELD = 2;
    private static final int NO_YIELD = 0;
    private static final CookingYields ITS_COOKING_YIELDS = new CookingYields(ITS_PLANT_YIELD,
            ITS_YIELD_OF_THE_FOOD_TYPE_IT_COOKS, NO_YIELD);

    private final StaffSpecies species = new StaffSpecies(SpeciesType.PYROPHORE, ITS_REQUIREMENTS,
            ITS_COOKING_YIELDS);

    @Test
    void givenItsOwnRequirements_whenIsSuitedTo_thenTrue() {
        assertTrue(species.isSuitedTo(ITS_REQUIREMENTS));
    }

    @Test
    void givenOtherRequirements_whenIsSuitedTo_thenFalse() {
        assertFalse(species.isSuitedTo(OTHER_REQUIREMENTS));
    }

    @Test
    void givenAFoodTypeItCooks_whenProduces_thenTrue() {
        assertTrue(species.produces(A_FOOD_TYPE_IT_COOKS));
    }

    @Test
    void givenAFoodTypeItCannotCook_whenProduces_thenFalse() {
        assertFalse(species.produces(A_FOOD_TYPE_IT_CANNOT_COOK));
    }

    @Test
    void whenCookingYield_thenTheYieldOfThatFoodType() {
        assertEquals(ITS_YIELD_OF_THE_FOOD_TYPE_IT_COOKS, species.cookingYield(A_FOOD_TYPE_IT_COOKS));
    }

    @Test
    void givenEachFoodType_whenCookingYield_thenTheYieldDeclaredForThatFoodType() {
        assertEquals(ITS_PLANT_YIELD, species.cookingYield(FoodType.PLANT));
        assertEquals(ITS_YIELD_OF_THE_FOOD_TYPE_IT_COOKS, species.cookingYield(FoodType.MEAT));
        assertEquals(NO_YIELD, species.cookingYield(FoodType.MINERAL));
    }
}
