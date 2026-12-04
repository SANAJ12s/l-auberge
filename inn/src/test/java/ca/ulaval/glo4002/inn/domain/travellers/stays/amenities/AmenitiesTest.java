package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.travellers.diet.CarnivoreDiet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Diet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.HerbivoreDiet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.LithovoreDiet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

import static org.junit.jupiter.api.Assertions.*;

class AmenitiesTest {

    private static final Diet A_CHOSEN_DIET = new LithovoreDiet();
    private static final Diet ANOTHER_CHOSEN_DIET = new CarnivoreDiet();
    private static final Amenity A_SET_MENU_AMENITY = new SetMenuAmenity();
    private static final Amenity A_HALF_BOARD_AMENITY = new HalfBoardAmenity();
    private static final Amenity A_CHOSEN_DIET_AMENITY = new ChosenDietAmenity(A_CHOSEN_DIET);
    private static final Amenity ANOTHER_CHOSEN_DIET_AMENITY = new ChosenDietAmenity(ANOTHER_CHOSEN_DIET);
    private static final int A_NIGHT = 6;
    private static final Piece AN_AMOUNT = new Piece(BigDecimal.valueOf(100.00));
    private static final Piece A_COMFORT_RATE = new Piece(BigDecimal.valueOf(150));
    private static final int A_NUMBER_OF_PORTIONS = 20;
    private static final Meal A_MEAL = new Meal(A_NUMBER_OF_PORTIONS, new HerbivoreDiet());
    private static final Meal A_THREE_PORTION_MEAL = new Meal(3, new HerbivoreDiet());

    private Amenities amenities;

    @Test
    void givenNoAmenities_whenApplyingAmenities_thenNothingChanges() {
        amenities = new Amenities(List.of());

        Piece price = amenities.applyPricing(A_NIGHT, AN_AMOUNT);
        Meal meal = amenities.applyAmenities(A_NIGHT, A_MEAL);

        assertEquals(AN_AMOUNT, price);
        assertEquals(A_MEAL, meal);
    }

    @Test
    void givenHalfBoardAmenity_whenApplyingAmenities_thenPriceGetsReduced() {
        amenities = new Amenities(List.of(A_HALF_BOARD_AMENITY));

        Piece price = amenities.applyPricing(A_NIGHT, AN_AMOUNT);

        Piece expectedAmount = AN_AMOUNT.multiply(BigDecimal.valueOf(0.80));
        assertEquals(expectedAmount, price);
    }

    @Test
    void givenHalfBoardAmenity_whenApplyingAmenities_thenHalvePortions() {
        amenities = new Amenities(List.of(A_HALF_BOARD_AMENITY));

        Meal meal = amenities.applyAmenities(A_NIGHT, A_MEAL);

        int expectedPortions = A_NUMBER_OF_PORTIONS / 2;
        assertEquals(expectedPortions, meal.appetite());
    }

    @Test
    void givenSetMenuAmenity_whenApplyingAmenities_thenAddsFee() {
        amenities = new Amenities(List.of(A_SET_MENU_AMENITY));

        Piece price = amenities.applyPricing(A_NIGHT, AN_AMOUNT);

        Piece expectedAmount = AN_AMOUNT.add(new Piece(BigDecimal.valueOf(40.00)));
        assertEquals(expectedAmount, price);
    }

    @Test
    void givenSetMenuAmenity_whenApplyingAmenities_thenAddsAPortion() {
        amenities = new Amenities(List.of(A_SET_MENU_AMENITY));

        Meal meal = amenities.applyAmenities(A_NIGHT, A_MEAL);

        int expectedPortions = A_NUMBER_OF_PORTIONS + 1;
        assertEquals(expectedPortions, meal.appetite());
    }

    @Test
    void givenChosenDietAmenity_whenApplyingAmenities_thenAddsFee() {
        amenities = new Amenities(List.of(A_CHOSEN_DIET_AMENITY));

        Piece price = amenities.applyPricing(A_NIGHT, AN_AMOUNT);

        Piece expectedAmount = AN_AMOUNT.multiply(BigDecimal.valueOf(1.25));
        assertEquals(expectedAmount, price);
    }

    @Test
    void givenChosenDietAmenity_whenApplyingAmenities_thenSetsDiet() {
        amenities = new Amenities(List.of(A_CHOSEN_DIET_AMENITY));

        Meal meal = amenities.applyAmenities(A_NIGHT, A_MEAL);

        assertEquals(A_CHOSEN_DIET, meal.diet());
    }

    @Test
    void givenMultipleAmenities_whenApplyingAmenities_thenAppliesInCorrectOrder() {
        amenities = new Amenities(List.of(A_CHOSEN_DIET_AMENITY, A_SET_MENU_AMENITY));

        Piece price = amenities.applyPricing(A_NIGHT, AN_AMOUNT);

        Piece expectedAmount = new Piece(BigDecimal.valueOf((AN_AMOUNT.getAmount().floatValue() * 1.25) + 40));
        Piece inverseOrderAmount = new Piece(BigDecimal.valueOf((AN_AMOUNT.getAmount().floatValue() + 40) * 1.25));
        assertEquals(expectedAmount, price);
        assertNotEquals(inverseOrderAmount, price);
    }

    @Test
    void givenMultipleChosenDietAmenities_whenApplyingAmenities_thenDietIsLastChosen() {
        amenities = new Amenities(List.of(A_CHOSEN_DIET_AMENITY, ANOTHER_CHOSEN_DIET_AMENITY));

        Meal meal = amenities.applyAmenities(A_NIGHT, A_MEAL);

        assertEquals(ANOTHER_CHOSEN_DIET, meal.diet());
    }

    @Test
    void givenMultipleChosenDietAmenities_whenApplyingAmenities_thenFeeIsDoublyApplied() {
        amenities = new Amenities(List.of(A_CHOSEN_DIET_AMENITY, ANOTHER_CHOSEN_DIET_AMENITY));

        Piece price = amenities.applyPricing(A_NIGHT, AN_AMOUNT);

        Piece expectedAmount = AN_AMOUNT.multiply(BigDecimal.valueOf(1.25)).multiply(BigDecimal.valueOf(1.25));
        assertEquals(expectedAmount, price);
    }

    @Test
    void givenThreeChosenDiets_whenApplyingPricing_thenRateIsRoundedOnlyOnceAtTheEnd() {
        amenities = new Amenities(List.of(A_CHOSEN_DIET_AMENITY, A_CHOSEN_DIET_AMENITY, ANOTHER_CHOSEN_DIET_AMENITY));

        Piece price = amenities.applyPricing(A_NIGHT, A_COMFORT_RATE);

        assertEquals(new Piece(new BigDecimal("292.97")), price);
    }

    @Test
    void givenHalfBoardThenSetMenu_whenApplyingPricing_thenFeeIsAddedAfterTheDiscount() {
        amenities = new Amenities(List.of(A_HALF_BOARD_AMENITY, A_SET_MENU_AMENITY));

        Piece price = amenities.applyPricing(A_NIGHT, A_COMFORT_RATE);

        assertEquals(new Piece(BigDecimal.valueOf(160)), price);
    }

    @Test
    void givenSetMenuThenHalfBoard_whenApplyingAmenities_thenHalvesLast() {
        amenities = new Amenities(List.of(A_SET_MENU_AMENITY, A_HALF_BOARD_AMENITY));

        Meal meal = amenities.applyAmenities(A_NIGHT, A_THREE_PORTION_MEAL);

        assertEquals(2, meal.appetite());
    }

    @Test
    void givenHalfBoardThenSetMenu_whenApplyingAmenities_thenAddsPortionLast() {
        amenities = new Amenities(List.of(A_HALF_BOARD_AMENITY, A_SET_MENU_AMENITY));

        Meal meal = amenities.applyAmenities(A_NIGHT, A_THREE_PORTION_MEAL);

        assertEquals(3, meal.appetite());
    }

    @Test
    void whenTypes_thenReturnsTypesInSubscriptionOrder() {
        amenities = new Amenities(List.of(A_HALF_BOARD_AMENITY, A_SET_MENU_AMENITY, A_HALF_BOARD_AMENITY));

        List<AmenityType> types = amenities.types();

        assertEquals(List.of(AmenityType.HALF_BOARD, AmenityType.SET_MENU, AmenityType.HALF_BOARD), types);
    }
}
