package ca.ulaval.glo4002.inn.domain.species;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.diet.CarnivoreDiet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.HerbivoreDiet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;
import ca.ulaval.glo4002.inn.domain.travellers.diet.OmnivoreDiet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpeciesTest {

    private static final Form ORDINARY_FORM = new Form(SpeciesType.PYROPHORE,
            new Requirements(Atmosphere.STANDARD, Gravity.NORMAL, Temperature.HOT), new CarnivoreDiet());
    private static final Form METAMORPH_FORM = new Form(SpeciesType.METAMORPH,
            new Requirements(Atmosphere.STANDARD, Gravity.NORMAL, Temperature.TEMPERATE), new OmnivoreDiet());
    private static final Form MODEL_FORM = new Form(SpeciesType.MERFOLK,
            new Requirements(Atmosphere.HUMID, Gravity.LIGHT, Temperature.COLD), new HerbivoreDiet());
    private static final int AN_APPETITE = 3;
    private static final ExistenceNumber A_COPIED_EXISTENCE_NUMBER = new ExistenceNumber("EX-12");

    private final Species ordinary = new Species(ORDINARY_FORM, new NoMetamorphosis());
    private final Species metamorph = new Species(METAMORPH_FORM, new Shapeshifting());
    private final Species model = new Species(MODEL_FORM, new NoMetamorphosis());

    @Test
    void givenItsOwnRequirements_whenIsSuitedTo_thenTrue() {
        assertTrue(ordinary.isSuitedTo(ORDINARY_FORM.requirements()));
    }

    @Test
    void givenOtherRequirements_whenIsSuitedTo_thenFalse() {
        assertFalse(ordinary.isSuitedTo(MODEL_FORM.requirements()));
    }

    @Test
    void whenMealFor_thenMealHasTheAppetiteAndTheDietOfTheSpecies() {
        assertEquals(new Meal(AN_APPETITE, ORDINARY_FORM.diet()), ordinary.mealFor(AN_APPETITE));
    }

    @Test
    void givenAnOrdinarySpecies_whenCanMetamorph_thenFalse() {
        assertFalse(ordinary.canMetamorph());
    }

    @Test
    void givenAMetamorph_whenCanMetamorph_thenTrue() {
        assertTrue(metamorph.canMetamorph());
    }

    @Test
    void givenAnOrdinarySpecies_whenMetamorphInto_thenKeepsItsOwnForm() {
        ordinary.metamorphInto(model.formToCopy(A_COPIED_EXISTENCE_NUMBER));

        assertTrue(ordinary.isSuitedTo(ORDINARY_FORM.requirements()));
        assertEquals(new Meal(AN_APPETITE, ORDINARY_FORM.diet()), ordinary.mealFor(AN_APPETITE));
    }

    @Test
    void givenAMetamorph_whenMetamorphInto_thenIsSuitedToTheModelRequirementsOnly() {
        metamorph.metamorphInto(model.formToCopy(A_COPIED_EXISTENCE_NUMBER));

        assertTrue(metamorph.isSuitedTo(MODEL_FORM.requirements()));
        assertFalse(metamorph.isSuitedTo(METAMORPH_FORM.requirements()));
    }

    @Test
    void givenAMetamorph_whenMetamorphInto_thenEatsTheModelDiet() {
        metamorph.metamorphInto(model.formToCopy(A_COPIED_EXISTENCE_NUMBER));

        assertEquals(new Meal(AN_APPETITE, MODEL_FORM.diet()), metamorph.mealFor(AN_APPETITE));
    }

    @Test
    void givenAMetamorphInAnotherForm_whenType_thenStillMetamorph() {
        metamorph.metamorphInto(model.formToCopy(A_COPIED_EXISTENCE_NUMBER));

        assertEquals(SpeciesType.METAMORPH, metamorph.type());
    }

    @Test
    void givenAnOrdinarySpecies_whenCurrentFormAndCopiedFrom_thenBothNull() {
        assertNull(ordinary.currentForm());
        assertNull(ordinary.copiedFrom());
    }

    @Test
    void givenAMetamorphInItsNaturalForm_whenCurrentFormAndCopiedFrom_thenMetamorphAndNull() {
        assertEquals(SpeciesType.METAMORPH, metamorph.currentForm());
        assertNull(metamorph.copiedFrom());
    }

    @Test
    void givenAMetamorphInAnotherForm_whenCurrentFormAndCopiedFrom_thenModelTypeAndCopiedTraveller() {
        metamorph.metamorphInto(model.formToCopy(A_COPIED_EXISTENCE_NUMBER));

        assertEquals(SpeciesType.MERFOLK, metamorph.currentForm());
        assertEquals(A_COPIED_EXISTENCE_NUMBER, metamorph.copiedFrom());
    }

    @Test
    void givenAMetamorphInAnotherForm_whenRevertToNaturalForm_thenCurrentFormIsMetamorphAndCopiedFromNull() {
        metamorph.metamorphInto(model.formToCopy(A_COPIED_EXISTENCE_NUMBER));

        metamorph.revertToNaturalForm();

        assertEquals(SpeciesType.METAMORPH, metamorph.currentForm());
        assertNull(metamorph.copiedFrom());
    }

    @Test
    void givenAMetamorphInAnotherForm_whenRevertToNaturalForm_thenRecoversItsOwnForm() {
        metamorph.metamorphInto(model.formToCopy(A_COPIED_EXISTENCE_NUMBER));

        metamorph.revertToNaturalForm();

        assertTrue(metamorph.isSuitedTo(METAMORPH_FORM.requirements()));
        assertEquals(new Meal(AN_APPETITE, METAMORPH_FORM.diet()), metamorph.mealFor(AN_APPETITE));
    }
}
