package ca.ulaval.glo4002.inn.domain.species;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.travellers.diet.CarnivoreDiet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Diet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietFactory;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietType;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SpeciesFactoryTest {

    private static final SpeciesType A_SPECIES_TYPE = SpeciesType.PYROPHORE;
    private static final DietType THE_DIET_TYPE_OF_THAT_SPECIES = DietType.CARNIVORE;
    private static final Diet THE_DIET_GIVEN_BY_THE_DIET_FACTORY = new CarnivoreDiet();
    private static final int AN_APPETITE = 3;

    @Mock
    private DietFactory dietFactory;

    @InjectMocks
    private SpeciesFactory speciesFactory;

    @Test
    void whenCreateSpecies_thenSpeciesIsOfTheRequestedType() {
        Species species = speciesFactory.createSpecies(A_SPECIES_TYPE);

        assertEquals(A_SPECIES_TYPE, species.type());
    }

    @Test
    void whenCreateSpecies_thenSpeciesEatsTheDietGivenByTheDietFactory() {
        when(dietFactory.createDiet(THE_DIET_TYPE_OF_THAT_SPECIES)).thenReturn(THE_DIET_GIVEN_BY_THE_DIET_FACTORY);

        Species species = speciesFactory.createSpecies(A_SPECIES_TYPE);

        assertEquals(new Meal(AN_APPETITE, THE_DIET_GIVEN_BY_THE_DIET_FACTORY), species.mealFor(AN_APPETITE));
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
        NonMetamorphableSpecies species = speciesFactory.createStaffSpecies("MENHIR");

        assertEquals(SpeciesType.MENHIR, species.type());
    }

    @Test
    void givenAnUnknownSpeciesName_whenCreateStaffSpecies_thenNoSpecies() {
        NonMetamorphableSpecies species = speciesFactory.createStaffSpecies("DRAGON");

        assertNull(species);
    }

    @Test
    void givenTheMetamorphName_whenCreateStaffSpecies_thenNoSpecies() {
        NonMetamorphableSpecies species = speciesFactory.createStaffSpecies("METAMORPHE");

        assertNull(species);
    }

    @Test
    void whenCreateStaffSpecies_thenSpeciesCooksWithTheYieldsOfItsType() {
        NonMetamorphableSpecies species = speciesFactory.createStaffSpecies("MENHIR");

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
