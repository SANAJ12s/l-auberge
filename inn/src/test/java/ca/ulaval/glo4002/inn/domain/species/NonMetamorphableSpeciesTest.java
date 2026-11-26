package ca.ulaval.glo4002.inn.domain.species;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.travellers.diet.CarnivoreDiet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Diet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NonMetamorphableSpeciesTest {

    private static final Requirements ITS_REQUIREMENTS = new Requirements(Atmosphere.STANDARD, Gravity.NORMAL,
            Temperature.HOT);
    private static final Requirements OTHER_REQUIREMENTS = new Requirements(Atmosphere.HUMID, Gravity.LIGHT,
            Temperature.COLD);
    private static final Diet ITS_DIET = new CarnivoreDiet();
    private static final FoodType A_FOOD_TYPE_IT_COOKS = FoodType.MEAT;
    private static final int ITS_YIELD_OF_THE_FOOD_TYPE_IT_COOKS = 10;
    private static final FoodType A_FOOD_TYPE_IT_CANNOT_COOK = FoodType.MINERAL;
    private static final int NO_YIELD = 0;
    private static final Map<FoodType, Integer> ITS_COOKING_YIELDS = Map.of(
            A_FOOD_TYPE_IT_COOKS, ITS_YIELD_OF_THE_FOOD_TYPE_IT_COOKS,
            A_FOOD_TYPE_IT_CANNOT_COOK, NO_YIELD);
    private static final int AN_APPETITE = 3;

    private NonMetamorphableSpecies species;

    @BeforeEach
    void setUp() {
        species = new Pyrophore(ITS_REQUIREMENTS, ITS_DIET, ITS_COOKING_YIELDS);
    }

    @Test
    void givenItsOwnRequirements_whenIsSuitedTo_thenTrue() {
        boolean suited = species.isSuitedTo(ITS_REQUIREMENTS);

        assertTrue(suited);
    }

    @Test
    void givenOtherRequirements_whenIsSuitedTo_thenFalse() {
        boolean suited = species.isSuitedTo(OTHER_REQUIREMENTS);

        assertFalse(suited);
    }

    @Test
    void whenMealFor_thenMealHasTheAppetiteAndTheDietOfTheSpecies() {
        Meal meal = species.mealFor(AN_APPETITE);

        assertEquals(new Meal(AN_APPETITE, ITS_DIET), meal);
    }

    @Test
    void givenAFoodTypeItCooks_whenProduces_thenTrue() {
        boolean produces = species.produces(A_FOOD_TYPE_IT_COOKS);

        assertTrue(produces);
    }

    @Test
    void givenAFoodTypeItCannotCook_whenProduces_thenFalse() {
        boolean produces = species.produces(A_FOOD_TYPE_IT_CANNOT_COOK);

        assertFalse(produces);
    }

    @Test
    void whenCookingYield_thenTheYieldOfThatFoodType() {
        int cookingYield = species.cookingYield(A_FOOD_TYPE_IT_COOKS);

        assertEquals(ITS_YIELD_OF_THE_FOOD_TYPE_IT_COOKS, cookingYield);
    }
}
