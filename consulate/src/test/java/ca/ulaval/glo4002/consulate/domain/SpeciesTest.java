package ca.ulaval.glo4002.consulate.domain;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpeciesTest {

    private static final String A_VALID_SPECIES_NAME = "QUIDAM";
    private static final String A_LOWERCASE_SPECIES_NAME = "plantagenet";

    @Test
    void whenGettingLaneEntryType_thenQuidamAndPyrophoreUsePortal() {
        assertEquals(LaneEntryType.PORTAL, Species.QUIDAM.getLaneEntryType());
        assertEquals(LaneEntryType.PORTAL, Species.PYROPHORE.getLaneEntryType());
    }

    @Test
    void whenGettingLaneEntryType_thenPlantagenetAndMerfolkUseCurrent() {
        assertEquals(LaneEntryType.CURRENT, Species.PLANTAGENET.getLaneEntryType());
        assertEquals(LaneEntryType.CURRENT, Species.MERFOLK.getLaneEntryType());
    }

    @Test
    void whenGettingLaneEntryType_thenMenhirUsesConvoy() {
        assertEquals(LaneEntryType.CONVOY, Species.MENHIR.getLaneEntryType());
    }

    @Test
    void whenConvertingValidString_thenReturnsMatchingSpecies() {
        assertEquals(Species.QUIDAM, Species.fromString(A_VALID_SPECIES_NAME));
    }

    @Test
    void whenConvertingLowercaseString_thenReturnsMatchingSpecies() {
        assertEquals(Species.PLANTAGENET, Species.fromString(A_LOWERCASE_SPECIES_NAME));
    }
}
