package ca.ulaval.glo4002.inn.domain.staff;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.travellers.Species;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmployeeTest {

    private static final String A_NAME = "Ortie";
    private static final Species A_SPECIES = Species.PLANTAGENET;
    private static final Post A_POST = Post.KITCHEN;
    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int NO_CONSECUTIVE_NIGHTS = 0;

    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = new Employee(A_NAME, A_SPECIES);
    }

    @Test
    void givenThreeConsecutiveNightsOnAPost_whenEndNight_thenEmployeeIsExhausted() {
        employee.assignPost(A_POST, A_FOOD_TYPE);
        employee.endNight();
        employee.assignPost(A_POST, A_FOOD_TYPE);
        employee.endNight();
        employee.assignPost(A_POST, A_FOOD_TYPE);

        employee.endNight();

        assertTrue(employee.isExhausted());
    }

    @Test
    void givenTwoConsecutiveNightsOnAPost_whenEndNight_thenEmployeeIsNotExhausted() {
        employee.assignPost(A_POST, A_FOOD_TYPE);
        employee.endNight();
        employee.assignPost(A_POST, A_FOOD_TYPE);

        employee.endNight();

        assertFalse(employee.isExhausted());
    }

    @Test
    void givenAnExhaustedEmployee_whenEndNightWithoutPost_thenEmployeeIsNoLongerExhausted() {
        employee.assignPost(A_POST, A_FOOD_TYPE);
        employee.endNight();
        employee.assignPost(A_POST, A_FOOD_TYPE);
        employee.endNight();
        employee.assignPost(A_POST, A_FOOD_TYPE);
        employee.endNight();
        employee.startNight();

        employee.endNight();

        assertFalse(employee.isExhausted());
    }

    @Test
    void givenANightWithoutPost_whenEndNight_thenConsecutiveNightsAreResetToZero() {
        employee.assignPost(A_POST, A_FOOD_TYPE);
        employee.endNight();
        employee.startNight();

        employee.endNight();

        assertEquals(NO_CONSECUTIVE_NIGHTS, employee.getConsecutiveNights());
    }

    @Test
    void givenThreeConsecutiveNightsOnAPost_whenEndNight_thenEmployeeStillShowsThePostHeHeld() {
        employee.assignPost(A_POST, A_FOOD_TYPE);
        employee.endNight();
        employee.assignPost(A_POST, A_FOOD_TYPE);
        employee.endNight();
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
}
