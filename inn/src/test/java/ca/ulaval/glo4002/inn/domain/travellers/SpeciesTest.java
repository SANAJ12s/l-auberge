package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpeciesTest {

    private static final Species A_SPECIES = Species.PYROPHORE;
    private static final FoodType A_FOOD_TYPE_IT_COOKS = FoodType.MEAT;
    private static final FoodType A_FOOD_TYPE_IT_CANNOT_COOK = FoodType.MINERAL;
    private static final Requirements AN_REQUIREMENTS_NO_SPECIES_NEEDS = new Requirements(Atmosphere.STANDARD,
            Gravity.NORMAL,
            Temperature.COLD);
    private static final Requirements THE_INVALID_REQUIREMENTS = new Requirements(Atmosphere.INVALID, Gravity.INVALID,
            Temperature.INVALID);
    private static final String A_LOWER_CASE_NAME = "menhir";
    private static final String AN_UNKNOWN_NAME = "DRAGON";

    @Test
    void givenLowerCaseName_whenFromString_thenReturnsMatchingSpecies() {
        Species species = Species.fromString(A_LOWER_CASE_NAME);

        assertEquals(Species.MENHIR, species);
    }

    @Test
    void givenUnknownName_whenFromString_thenReturnsInvalid() {
        Species species = Species.fromString(AN_UNKNOWN_NAME);

        assertEquals(Species.INVALID, species);
    }

    @Test
    void givenTheAmbianceOfASpecies_whenSuitedTo_thenReturnsThatSpecies() {
        List<Species> suited = Species.suitedTo(A_SPECIES.getSuitableAmbiance());

        assertEquals(List.of(A_SPECIES), suited);
    }

    @Test
    void givenAnAmbianceNoSpeciesNeeds_whenSuitedTo_thenReturnsNoSpecies() {
        List<Species> suited = Species.suitedTo(AN_REQUIREMENTS_NO_SPECIES_NEEDS);

        assertTrue(suited.isEmpty());
    }

    @Test
    void givenTheInvalidAmbiance_whenSuitedTo_thenInvalidIsExcluded() {
        List<Species> suited = Species.suitedTo(THE_INVALID_REQUIREMENTS);

        assertTrue(suited.isEmpty());
    }

    @Test
    void givenAFoodTypeTheSpeciesCooks_whenProduces_thenTrue() {
        boolean produces = A_SPECIES.produces(A_FOOD_TYPE_IT_COOKS);

        assertTrue(produces);
    }

    @Test
    void givenAFoodTypeTheSpeciesCannotCook_whenProduces_thenFalse() {
        boolean produces = A_SPECIES.produces(A_FOOD_TYPE_IT_CANNOT_COOK);

        assertFalse(produces);
    }
}
