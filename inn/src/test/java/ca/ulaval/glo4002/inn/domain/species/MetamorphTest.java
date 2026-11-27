package ca.ulaval.glo4002.inn.domain.species;

import java.util.HashMap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.diet.*;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MetamorphTest {

    private static final Requirements METAMORPH_REQUIREMENTS = new Requirements(
            Atmosphere.STANDARD, Gravity.NORMAL, Temperature.TEMPERATE);
    private static final Diet METAMORPH_DIET = new OmnivoreDiet();
    private static final Requirements TRANSFORMED_REQUIREMENTS = new Requirements(
            Atmosphere.HUMID, Gravity.LIGHT, Temperature.COLD);
    private static final Diet TRANSFORMED_DIET = new HerbivoreDiet();
    private static final int AN_APPETITE = 15;
    private static final ExistenceNumber A_COPIED_EXISTENCE_NUMBER = new ExistenceNumber("EX-105");
    private static final NonMetamorphableSpecies A_TRANSFORMED_FORM = new Merfolk(
            TRANSFORMED_REQUIREMENTS, TRANSFORMED_DIET, new HashMap<>());

    private Metamorph metamorph;

    @BeforeEach
    void setUp() {
        metamorph = new Metamorph(METAMORPH_REQUIREMENTS, METAMORPH_DIET);
    }

    @Test
    void whenIsSuitedTo_thenIsSuitedToMetamorphRequirements() {
        boolean isSuitedTo = metamorph.isSuitedTo(METAMORPH_REQUIREMENTS);

        assertTrue(isSuitedTo);
    }

    @Test
    void givenIsMetamorphed_whenIsSuitedTo_thenIsNotSuitedToMetamorphRequirements() {
        metamorph.transform(A_TRANSFORMED_FORM, A_COPIED_EXISTENCE_NUMBER);

        boolean isSuitedTo = metamorph.isSuitedTo(METAMORPH_REQUIREMENTS);

        assertFalse(isSuitedTo);
    }

    @Test
    void givenIsMetamorphed_whenIsSuitedTo_thenIsSuitedToTransformedRequirements() {
        metamorph.transform(A_TRANSFORMED_FORM, A_COPIED_EXISTENCE_NUMBER);

        boolean isSuitedTo = metamorph.isSuitedTo(TRANSFORMED_REQUIREMENTS);

        assertTrue(isSuitedTo);
    }

    @Test
    void whenMealFor_thenUsesBaseDiet() {
        Meal expectedMeal = metamorph.mealFor(AN_APPETITE);

        assertEquals(METAMORPH_DIET, expectedMeal.diet());
    }

    @Test
    void givenIsMetamorphed_whenMealFor_thenUsesCurrentFormDiet() {
        metamorph.transform(A_TRANSFORMED_FORM, A_COPIED_EXISTENCE_NUMBER);

        Meal expectedMeal = metamorph.mealFor(AN_APPETITE);

        assertEquals(TRANSFORMED_DIET, expectedMeal.diet());
    }
}
