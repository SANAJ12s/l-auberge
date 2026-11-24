package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.travellers.diet.HerbivoreDiet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class AmenityTest {

    private static final int THE_NIGHT_IT_TAKES_EFFECT = 6;
    private static final int THE_NIGHT_BEFORE = THE_NIGHT_IT_TAKES_EFFECT - 1;
    private static final Meal A_MEAL = new Meal(3, new HerbivoreDiet());
    private static final Piece A_RATE = new Piece(BigDecimal.valueOf(150));

    private Amenity amenity;

    @BeforeEach
    void setUp() {
        amenity = new SetMenuAmenity();
        amenity.takeEffectFrom(THE_NIGHT_IT_TAKES_EFFECT);
    }

    @Test
    void givenANightItIsEffective_whenApplyToMeal_thenMealIsTransformed() {
        Meal meal = amenity.applyToMeal(THE_NIGHT_IT_TAKES_EFFECT, A_MEAL);

        assertEquals(A_MEAL.withOneMorePortion(), meal);
    }

    @Test
    void givenANightBeforeItTakesEffect_whenApplyToMeal_thenMealIsUnchanged() {
        Meal meal = amenity.applyToMeal(THE_NIGHT_BEFORE, A_MEAL);

        assertEquals(A_MEAL, meal);
    }

    @Test
    void givenANightItIsEffective_whenCalculateAmenityPricing_thenRateIsPriced() {
        Piece rate = amenity.calculateAmenityPricing(THE_NIGHT_IT_TAKES_EFFECT, A_RATE);

        Piece theRateWithTheSetMenuFee = A_RATE.add(new Piece(BigDecimal.valueOf(40)));
        assertEquals(theRateWithTheSetMenuFee.getAmount(), rate.getAmount());
    }

    @Test
    void givenANightBeforeItTakesEffect_whenCalculateAmenityPricing_thenRateIsUnchanged() {
        Piece rate = amenity.calculateAmenityPricing(THE_NIGHT_BEFORE, A_RATE);

        assertSame(A_RATE, rate);
    }
}
