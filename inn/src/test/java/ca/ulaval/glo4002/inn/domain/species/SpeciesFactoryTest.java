package ca.ulaval.glo4002.inn.domain.species;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.travellers.diet.CarnivoreDiet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Diet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietFactory;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietType;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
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
}
