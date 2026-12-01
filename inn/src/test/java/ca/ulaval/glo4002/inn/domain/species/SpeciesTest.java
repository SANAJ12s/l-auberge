package ca.ulaval.glo4002.inn.domain.species;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.travellers.diet.CarnivoreDiet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpeciesTest {

    private static final Requirements PYROPHORE_REQUIREMENTS = new Requirements(Atmosphere.STANDARD, Gravity.NORMAL,
            Temperature.HOT);
    private static final Requirements OTHER_REQUIREMENTS = new Requirements(Atmosphere.HUMID, Gravity.LIGHT,
            Temperature.COLD);
    private static final int AN_APPETITE = 3;

    private final Species species = new Pyrophore();

    @Test
    void givenItsOwnRequirements_whenIsSuitedTo_thenTrue() {
        assertTrue(species.isSuitedTo(PYROPHORE_REQUIREMENTS));
    }

    @Test
    void givenOtherRequirements_whenIsSuitedTo_thenFalse() {
        assertFalse(species.isSuitedTo(OTHER_REQUIREMENTS));
    }

    @Test
    void whenMealFor_thenMealHasTheAppetiteAndTheDietOfTheSpecies() {
        assertEquals(new Meal(AN_APPETITE, new CarnivoreDiet()), species.mealFor(AN_APPETITE));
    }
}
