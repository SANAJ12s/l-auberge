package ca.ulaval.glo4002.inn.domain.species;

import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.travellers.diet.CarnivoreDiet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpeciesFactoryTest {

    private static final SpeciesType A_SPECIES_TYPE = SpeciesType.PYROPHORE;
    private static final int AN_APPETITE = 3;

    private final SpeciesFactory speciesFactory = new SpeciesFactory();

    @Test
    void whenCreateSpecies_thenSpeciesIsOfTheRequestedType() {
        Species species = speciesFactory.createSpecies(A_SPECIES_TYPE);

        assertEquals(A_SPECIES_TYPE, species.type());
    }

    @Test
    void whenCreateSpecies_thenSpeciesEatsTheDietOfItsType() {
        Species species = speciesFactory.createSpecies(A_SPECIES_TYPE);

        assertEquals(new Meal(AN_APPETITE, new CarnivoreDiet()), species.mealFor(AN_APPETITE));
    }

    @Test
    void givenALowerCaseSpeciesName_whenCreateSpecies_thenSpeciesIsOfThatType() {
        Species species = speciesFactory.createSpecies("pyrophore");

        assertEquals(SpeciesType.PYROPHORE, species.type());
    }

    @Test
    void givenAnUnknownSpeciesName_whenCreateSpecies_thenNoSpecies() {
        Species species = speciesFactory.createSpecies("DRAGON");

        assertNull(species);
    }

    @Test
    void givenAStaffSpeciesName_whenCreateStaffSpecies_thenSpeciesIsOfThatType() {
        StaffSpecies species = speciesFactory.createStaffSpecies("MENHIR");

        assertEquals(SpeciesType.MENHIR, species.type());
    }

    @Test
    void givenAnUnknownSpeciesName_whenCreateStaffSpecies_thenNoSpecies() {
        StaffSpecies species = speciesFactory.createStaffSpecies("DRAGON");

        assertNull(species);
    }

    @Test
    void givenTheMetamorphName_whenCreateStaffSpecies_thenNoSpecies() {
        StaffSpecies species = speciesFactory.createStaffSpecies("METAMORPH");

        assertNull(species);
    }

    @Test
    void whenCreateStaffSpecies_thenSpeciesCooksWithTheYieldsOfItsType() {
        StaffSpecies species = speciesFactory.createStaffSpecies("MENHIR");

        assertEquals(12, species.cookingYield(FoodType.MINERAL));
    }

    @Test
    void givenTheRequirementsOfASpecies_whenStaffSpeciesSuitedTo_thenThatSpeciesType() {
        Requirements menhirRequirements = new Requirements(Atmosphere.STANDARD, Gravity.HEAVY, Temperature.COLD);

        List<SpeciesType> suited = speciesFactory.staffSpeciesSuitedTo(menhirRequirements);

        assertEquals(List.of(SpeciesType.MENHIR), suited);
    }

    @Test
    void givenRequirementsNoSpeciesNeeds_whenStaffSpeciesSuitedTo_thenNoSpecies() {
        Requirements requirementsNoSpeciesNeeds = new Requirements(Atmosphere.STANDARD, Gravity.NORMAL,
                Temperature.COLD);

        List<SpeciesType> suited = speciesFactory.staffSpeciesSuitedTo(requirementsNoSpeciesNeeds);

        assertTrue(suited.isEmpty());
    }
}
