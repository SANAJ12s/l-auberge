package ca.ulaval.glo4002.inn.domain.travellers.diet;

import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Portion;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MealTest {

    private static final Diet A_DIET = new HerbivoreDiet();
    private static final Diet ANOTHER_DIET = new CarnivoreDiet();
    private static final Diet AN_OMNIVORE_DIET = new OmnivoreDiet();
    private static final int AN_APPETITE = 5;
    private static final int AN_EVEN_APPETITE = 4;
    private static final int HALF_OF_THE_EVEN_APPETITE = 2;
    private static final int AN_ODD_APPETITE = 3;
    private static final int ROUNDED_UP_HALF_OF_THE_ODD_APPETITE = 2;
    private static final int NO_DEMAND = 0;

    @Test
    void whenWithOneMorePortion_thenAppetiteGrowsByOne() {
        Meal meal = new Meal(AN_APPETITE, A_DIET);

        Meal biggerMeal = meal.withOneMorePortion();

        assertEquals(new Meal(AN_APPETITE + 1, A_DIET), biggerMeal);
    }

    @Test
    void givenEvenAppetite_whenHalved_thenAppetiteIsHalf() {
        Meal meal = new Meal(AN_EVEN_APPETITE, A_DIET);

        Meal halvedMeal = meal.halved();

        assertEquals(new Meal(HALF_OF_THE_EVEN_APPETITE, A_DIET), halvedMeal);
    }

    @Test
    void givenOddAppetite_whenHalved_thenAppetiteIsTheRoundedUpHalf() {
        Meal meal = new Meal(AN_ODD_APPETITE, A_DIET);

        Meal halvedMeal = meal.halved();

        assertEquals(new Meal(ROUNDED_UP_HALF_OF_THE_ODD_APPETITE, A_DIET), halvedMeal);
    }

    @Test
    void whenWithDiet_thenOnlyTheDietChanges() {
        Meal meal = new Meal(AN_APPETITE, A_DIET);

        Meal mealWithAnotherDiet = meal.withDiet(ANOTHER_DIET);

        assertEquals(new Meal(AN_APPETITE, ANOTHER_DIET), mealWithAnotherDiet);
    }

    @Test
    void givenOmnivoreMeal_whenPortions_thenEachOfPlantAndMeatGetsTheRoundedUpHalf() {
        Meal meal = new Meal(AN_ODD_APPETITE, AN_OMNIVORE_DIET);

        List<Portion> portions = meal.portions();

        assertEquals(List.of(new Portion(FoodType.PLANT, ROUNDED_UP_HALF_OF_THE_ODD_APPETITE),
                new Portion(FoodType.MEAT, ROUNDED_UP_HALF_OF_THE_ODD_APPETITE)), portions);
    }

    @Test
    void givenOmnivoreMeal_whenDemandForMeat_thenItsShareOfTheAppetite() {
        Meal meal = new Meal(AN_ODD_APPETITE, AN_OMNIVORE_DIET);

        int demand = meal.demandFor(FoodType.MEAT);

        assertEquals(ROUNDED_UP_HALF_OF_THE_ODD_APPETITE, demand);
    }

    @Test
    void givenHerbivoreMeal_whenDemandForMineral_thenNothing() {
        Meal meal = new Meal(AN_ODD_APPETITE, A_DIET);

        int demand = meal.demandFor(FoodType.MINERAL);

        assertEquals(NO_DEMAND, demand);
    }
}
