package ca.ulaval.glo4002.inn.domain.staff;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;
import ca.ulaval.glo4002.inn.domain.species.StaffSpecies;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeTest {

    private static final String A_NAME = "Ortie";
    private static final Post A_POST = Post.KITCHEN;
    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int NO_CONSECUTIVE_NIGHTS = 0;
    private static final int ONE_NIGHT = 1;
    private static final int TWO_NIGHTS = 2;
    private static final int THREE_NIGHTS = 3;

    @Mock
    private StaffSpecies species;
    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = new Employee(A_NAME, species);
    }

    @Test
    void whenGetSpeciesType_thenTheTypeOfItsSpecies() {
        when(species.type()).thenReturn(SpeciesType.PLANTAGENET);

        SpeciesType speciesType = employee.getSpeciesType();

        assertEquals(SpeciesType.PLANTAGENET, speciesType);
    }

    @Test
    void givenThirdNightOnAPost_whenEndNight_thenIsExhausted() {
        givenNightsOnAPost(TWO_NIGHTS);
        employee.assignPost(A_POST, A_FOOD_TYPE);

        employee.endNight();

        assertTrue(employee.isExhausted());
    }

    @Test
    void givenSecondNightOnAPost_whenEndNight_thenIsNotExhausted() {
        givenNightsOnAPost(ONE_NIGHT);
        employee.assignPost(A_POST, A_FOOD_TYPE);

        employee.endNight();

        assertFalse(employee.isExhausted());
    }

    @Test
    void givenExhaustedEmployee_whenEndNightWithoutPost_thenIsNoLongerExhausted() {
        givenNightsOnAPost(THREE_NIGHTS);
        employee.startNight();

        employee.endNight();

        assertFalse(employee.isExhausted());
    }

    @Test
    void givenANightWithoutPost_whenEndNight_thenConsecutiveNightsAreReset() {
        givenNightsOnAPost(ONE_NIGHT);
        employee.startNight();

        employee.endNight();

        assertEquals(NO_CONSECUTIVE_NIGHTS, employee.getConsecutiveNights());
    }

    @Test
    void givenThirdNightOnAPost_whenEndNight_thenKeepsThePostHeHeld() {
        givenNightsOnAPost(TWO_NIGHTS);
        employee.assignPost(A_POST, A_FOOD_TYPE);

        employee.endNight();

        assertEquals(A_POST, employee.getCurrentPost());
        assertEquals(A_FOOD_TYPE, employee.getCurrentFoodType());
    }

    @Test
    void whenStartNight_thenThePreviousPostIsCleared() {
        employee.assignPost(A_POST, A_FOOD_TYPE);

        employee.startNight();

        assertNull(employee.getCurrentPost());
    }

    @Test
    void givenACopy_whenAssigningAPostToTheCopy_thenTheOriginalHasNoPost() {
        Employee copy = employee.copy();

        copy.assignPost(A_POST, A_FOOD_TYPE);

        assertNull(employee.getCurrentPost());
    }

    private void givenNightsOnAPost(int nights) {
        for (int night = 0; night < nights; night++) {
            employee.assignPost(A_POST, A_FOOD_TYPE);
            employee.endNight();
        }
    }
}
