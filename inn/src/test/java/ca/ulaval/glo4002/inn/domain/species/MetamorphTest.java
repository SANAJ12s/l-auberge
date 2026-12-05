package ca.ulaval.glo4002.inn.domain.species;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.diet.HerbivoreDiet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;
import ca.ulaval.glo4002.inn.domain.travellers.diet.OmnivoreDiet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MetamorphTest {

    private static final Requirements NATURAL_REQUIREMENTS = new Requirements(Atmosphere.STANDARD, Gravity.NORMAL,
            Temperature.TEMPERATE);
    private static final Requirements MODEL_REQUIREMENTS = new Requirements(Atmosphere.HUMID, Gravity.LIGHT,
            Temperature.COLD);
    private static final int AN_APPETITE = 3;
    private static final ExistenceNumber A_MODEL_EXISTENCE_NUMBER = new ExistenceNumber("EX-12");

    private final Metamorph metamorph = new Metamorph();
    private final Species model = new Merfolk();

    @Test
    void givenANewMetamorph_whenIsSuitedTo_thenSuitedToQuidamRequirements() {
        assertTrue(metamorph.isSuitedTo(NATURAL_REQUIREMENTS));
    }

    @Test
    void givenANewMetamorph_whenMealFor_thenEatsAnOmnivoreMeal() {
        assertEquals(new Meal(AN_APPETITE, new OmnivoreDiet()), metamorph.mealFor(AN_APPETITE));
    }

    @Test
    void whenImitate_thenIsSuitedToTheModelRequirementsOnly() {
        metamorph.imitate(model, A_MODEL_EXISTENCE_NUMBER);

        assertTrue(metamorph.isSuitedTo(MODEL_REQUIREMENTS));
        assertFalse(metamorph.isSuitedTo(NATURAL_REQUIREMENTS));
    }

    @Test
    void whenImitate_thenEatsTheModelDiet() {
        metamorph.imitate(model, A_MODEL_EXISTENCE_NUMBER);

        assertEquals(new Meal(AN_APPETITE, new HerbivoreDiet()), metamorph.mealFor(AN_APPETITE));
    }

    @Test
    void whenImitate_thenCurrentFormIsTheModelType() {
        metamorph.imitate(model, A_MODEL_EXISTENCE_NUMBER);

        assertEquals(SpeciesType.MERFOLK, metamorph.currentForm());
    }

    @Test
    void whenImitate_thenCopiedFromIsTheModel() {
        metamorph.imitate(model, A_MODEL_EXISTENCE_NUMBER);

        assertEquals(A_MODEL_EXISTENCE_NUMBER, metamorph.copiedFrom());
    }

    @Test
    void whenImitate_thenTypeIsStillMetamorph() {
        metamorph.imitate(model, A_MODEL_EXISTENCE_NUMBER);

        assertEquals(SpeciesType.METAMORPH, metamorph.type());
    }

    @Test
    void givenAMetamorphInAnotherForm_whenRevertToNaturalForm_thenCurrentFormIsMetamorph() {
        metamorph.imitate(model, A_MODEL_EXISTENCE_NUMBER);

        metamorph.revertToNaturalForm();

        assertEquals(SpeciesType.METAMORPH, metamorph.currentForm());
    }

    @Test
    void givenAMetamorphInAnotherForm_whenRevertToNaturalForm_thenCopiedFromIsNull() {
        metamorph.imitate(model, A_MODEL_EXISTENCE_NUMBER);

        metamorph.revertToNaturalForm();

        assertNull(metamorph.copiedFrom());
    }

    @Test
    void givenAMetamorphInAnotherForm_whenRevertToNaturalForm_thenRecoversItsOwnRequirements() {
        metamorph.imitate(model, A_MODEL_EXISTENCE_NUMBER);

        metamorph.revertToNaturalForm();

        assertTrue(metamorph.isSuitedTo(NATURAL_REQUIREMENTS));
    }

    @Test
    void givenAMetamorphInAnotherForm_whenRevertToNaturalForm_thenRecoversItsOwnDiet() {
        metamorph.imitate(model, A_MODEL_EXISTENCE_NUMBER);

        metamorph.revertToNaturalForm();

        assertEquals(new Meal(AN_APPETITE, new OmnivoreDiet()), metamorph.mealFor(AN_APPETITE));
    }

    @Test
    void givenAMetamorphInAnotherForm_whenNaturalForm_thenStillTheSameNaturalForm() {
        Species naturalForm = metamorph.naturalForm();

        metamorph.imitate(model, A_MODEL_EXISTENCE_NUMBER);

        assertSame(naturalForm, metamorph.naturalForm());
    }

    @Test
    void givenAnImitatingMetamorph_whenCopying_thenTheCopyImitatesTheSameModel() {
        metamorph.imitate(model, A_MODEL_EXISTENCE_NUMBER);

        Metamorph copy = metamorph.copy();

        assertEquals(A_MODEL_EXISTENCE_NUMBER, copy.copiedFrom());
    }

    @Test
    void givenACopy_whenTheCopyImitates_thenTheOriginalCopiesNobody() {
        Metamorph copy = metamorph.copy();

        copy.imitate(model, A_MODEL_EXISTENCE_NUMBER);

        assertNull(metamorph.copiedFrom());
    }
}
