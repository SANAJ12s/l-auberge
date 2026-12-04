package ca.ulaval.glo4002.consulate.domain.species;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpeciesFactoryTest {

    private static final String A_SPECIES_TYPE_STRING = "MerFOLK";
    private static final String AN_INVALID_SPECIES_TYPE_STRING = "Dragon";
    private static final SpeciesType A_SPECIES_TYPE = SpeciesType.MERFOLK;
    private static final Species AN_ASSOCIATED_SPECIES = new Merfolk();

    private final SpeciesFactory speciesFactory = new SpeciesFactory();

    @Test
    void givenValidSpeciesString_whenCreateSpecies_thenCreatesAssociatedSpecies() {
        Species result = speciesFactory.createSpecies(A_SPECIES_TYPE_STRING);

        assertEquals(AN_ASSOCIATED_SPECIES, result);
    }

    @Test
    void givenInvalidSpeciesString_whenCreateSpecies_thenReturnsNull() {
        Species result = speciesFactory.createSpecies(AN_INVALID_SPECIES_TYPE_STRING);

        assertNull(result);
    }

    @Test
    void givenValidSpeciesType_whenCreateSpecies_thenReturnsSpecies() {
        Species result = speciesFactory.createSpecies(A_SPECIES_TYPE);

        assertEquals(AN_ASSOCIATED_SPECIES, result);
    }
}
