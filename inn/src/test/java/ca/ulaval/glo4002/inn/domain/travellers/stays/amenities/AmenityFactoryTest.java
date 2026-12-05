package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.travellers.diet.CarnivoreDiet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Diet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietFactory;
import ca.ulaval.glo4002.inn.domain.travellers.diet.HerbivoreDiet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AmenityFactoryTest {

    private static final String CHOSEN_DIET = "CHOSEN_DIET";
    private static final String A_DIET_NAME = "MEAT";
    private static final String NO_DIET_NAME = null;

    @Mock
    private DietFactory dietFactory;
    @InjectMocks
    private AmenityFactory amenityFactory;

    @Test
    void givenSetMenu_whenCreateAmenity_thenSetMenuAmenity() {
        Amenity amenity = amenityFactory.createAmenity("SET_MENU", NO_DIET_NAME);

        assertInstanceOf(SetMenuAmenity.class, amenity);
    }

    @Test
    void givenHalfBoard_whenCreateAmenity_thenHalfBoardAmenity() {
        Amenity amenity = amenityFactory.createAmenity("HALF_BOARD", NO_DIET_NAME);

        assertInstanceOf(HalfBoardAmenity.class, amenity);
    }

    @Test
    void givenChosenDiet_whenCreateAmenity_thenAmenityImposesTheDietOfTheDietFactory() {
        Diet chosenDiet = new CarnivoreDiet();
        when(dietFactory.createDiet(A_DIET_NAME)).thenReturn(chosenDiet);

        Amenity amenity = amenityFactory.createAmenity(CHOSEN_DIET, A_DIET_NAME);

        Meal mealAfterAmenity = amenity.applyToMeal(1, new Meal(3, new HerbivoreDiet()));
        assertEquals(chosenDiet, mealAfterAmenity.diet());
    }

    @Test
    void givenUnknownAmenity_whenCreateAmenity_thenNoAmenity() {
        Amenity amenity = amenityFactory.createAmenity("SPA", NO_DIET_NAME);

        assertNull(amenity);
    }

    @Test
    void givenChosenDietWithoutDiet_whenCreateAmenity_thenNoAmenity() {
        Amenity amenity = amenityFactory.createAmenity(CHOSEN_DIET, NO_DIET_NAME);

        assertNull(amenity);
    }
}
