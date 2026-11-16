package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayFoodInfo;

import static org.junit.jupiter.api.Assertions.*;

class AmenitiesTest {

    private static final AmenitySubscribable A_SET_MENU_AMENITY = new SetMenuAmenity();
    private static final AmenitySubscribable A_HALF_BOARD_AMENITY = new HalfBoardAmenity();
    private static final AmenitySubscribable A_CHOSEN_DIET_AMENITY = new ChosenDietAmenity(FoodType.MINERAL);
    private static final AmenitySubscribable ANOTHER_CHOSEN_DIET_AMENITY = new ChosenDietAmenity(FoodType.MEAT);
    private static final Piece AN_AMOUNT = new Piece(BigDecimal.valueOf(100.00));
    private static final int A_NUMBER_OF_PORTIONS = 20;
    private static final StayFoodInfo A_STAY_FOOD_INFO = new StayFoodInfo(A_NUMBER_OF_PORTIONS, null);

    private Amenities amenities;

    @Test
    void givenNoAmenities_whenApplyingAmenities_thenNothingChanges() {
        amenities = new Amenities(List.of());

        AmenitySummary result = amenities.applyAmenities(AN_AMOUNT, A_STAY_FOOD_INFO);

        assertEquals(AN_AMOUNT, result.finalPrice());
        assertEquals(A_STAY_FOOD_INFO, result.stayFoodInfo());
    }

    @Test
    void givenHalfBoardAmenity_whenApplyingAmenities_thenPriceGetsReduced() {
        amenities = new Amenities(List.of(A_HALF_BOARD_AMENITY));

        AmenitySummary result = amenities.applyAmenities(AN_AMOUNT, A_STAY_FOOD_INFO);

        Piece expectedAmount = AN_AMOUNT.multiply(BigDecimal.valueOf(0.80));
        assertEquals(expectedAmount, result.finalPrice());
    }

    @Test
    void givenHalfBoardAmenity_whenApplyingAmenities_thenHalvePortions() {
        amenities = new Amenities(List.of(A_HALF_BOARD_AMENITY));

        AmenitySummary result = amenities.applyAmenities(AN_AMOUNT, A_STAY_FOOD_INFO);

        int expectedPortions = A_NUMBER_OF_PORTIONS / 2;
        assertEquals(expectedPortions, result.stayFoodInfo().appetite());
    }

    @Test
    void givenSetMenuAmenity_whenApplyingAmenities_thenAddsFee() {
        amenities = new Amenities(List.of(A_SET_MENU_AMENITY));

        AmenitySummary result = amenities.applyAmenities(AN_AMOUNT, A_STAY_FOOD_INFO);

        Piece expectedAmount = AN_AMOUNT.add(new Piece(BigDecimal.valueOf(40.00)));
        assertEquals(expectedAmount, result.finalPrice());
    }

    @Test
    void givenSetMenuAmenity_whenApplyingAmenities_thenAddsAPortion() {
        amenities = new Amenities(List.of(A_SET_MENU_AMENITY));

        AmenitySummary result = amenities.applyAmenities(AN_AMOUNT, A_STAY_FOOD_INFO);

        int expectedPortions = A_NUMBER_OF_PORTIONS + 1;
        assertEquals(expectedPortions, result.stayFoodInfo().appetite());
    }

    @Test
    void givenChosenDietAmenity_whenApplyingAmenities_thenAddsFee() {
        amenities = new Amenities(List.of(A_CHOSEN_DIET_AMENITY));

        AmenitySummary result = amenities.applyAmenities(AN_AMOUNT, A_STAY_FOOD_INFO);

        Piece expectedAmount = AN_AMOUNT.multiply(BigDecimal.valueOf(1.20));
        assertEquals(expectedAmount, result.finalPrice());
    }

    @Test
    void givenChosenDietAmenity_whenApplyingAmenities_thenSetsDiet() {
        amenities = new Amenities(List.of(A_CHOSEN_DIET_AMENITY));

        AmenitySummary result = amenities.applyAmenities(AN_AMOUNT, A_STAY_FOOD_INFO);

        FoodType expectedFoodType = FoodType.MINERAL;
        assertEquals(expectedFoodType, result.stayFoodInfo().chosenDiet());
    }

    @Test
    void givenMultipleAmenities_whenApplyingAmenities_thenAppliesInCorrectOrder() {
        amenities = new Amenities(List.of(A_CHOSEN_DIET_AMENITY, A_SET_MENU_AMENITY));

        AmenitySummary result = amenities.applyAmenities(AN_AMOUNT, A_STAY_FOOD_INFO);

        Piece expectedAmount = new Piece(BigDecimal.valueOf((AN_AMOUNT.getAmount().floatValue() * 1.25) + 40));
        Piece inverseOrderAmount = new Piece(BigDecimal.valueOf((AN_AMOUNT.getAmount().floatValue() + 40) * 1.25));
        assertEquals(expectedAmount, result.finalPrice());
        assertNotEquals(inverseOrderAmount, result.finalPrice());
    }

    @Test
    void givenMultipleChosenDietAmenities_whenApplyingAmenities_thenDietIsLastChosen() {
        amenities = new Amenities(List.of(A_CHOSEN_DIET_AMENITY, ANOTHER_CHOSEN_DIET_AMENITY));

        AmenitySummary result = amenities.applyAmenities(AN_AMOUNT, A_STAY_FOOD_INFO);

        FoodType expectedFoodType = FoodType.MEAT;
        assertEquals(expectedFoodType, result.stayFoodInfo().chosenDiet());
    }

    @Test
    void givenMultipleChosenDietAmenities_whenApplyingAmenities_thenFeeIsDoublyApplied() {
        amenities = new Amenities(List.of(A_CHOSEN_DIET_AMENITY, ANOTHER_CHOSEN_DIET_AMENITY));

        AmenitySummary result = amenities.applyAmenities(AN_AMOUNT, A_STAY_FOOD_INFO);

        Piece expectedAmount = AN_AMOUNT.multiply(BigDecimal.valueOf(1.25)).multiply(BigDecimal.valueOf(1.25));
        assertEquals(expectedAmount, result.finalPrice());
    }
}
