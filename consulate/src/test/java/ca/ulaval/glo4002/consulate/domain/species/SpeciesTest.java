package ca.ulaval.glo4002.consulate.domain.species;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

import static org.junit.jupiter.api.Assertions.*;

class SpeciesTest {

    private static final Species A_MERFOLK = new Merfolk();
    private static final LaneEntryType MERFOLK_LANE_TYPE = LaneEntryType.CURRENT;
    private static final SpeciesType MERFOLK_TYPE = SpeciesType.MERFOLK;
    private static final LaneEntryType QUIDAM_LANE_TYPE = LaneEntryType.PORTAL;
    private static final SpeciesType QUIDAM_TYPE = SpeciesType.QUIDAM;

    @Test
    void whenGettingLaneEntryType_thenReturnsCorrespondingToSpecies() {
        LaneEntryType result = A_MERFOLK.getLaneEntryType();

        assertEquals(MERFOLK_LANE_TYPE, result);
        assertNotEquals(QUIDAM_LANE_TYPE, result);
    }

    @Test
    void whenGettingSpeciesType_thenReturnsCorrespondingToSpecies() {
        SpeciesType result = A_MERFOLK.type();

        assertEquals(MERFOLK_TYPE, result);
        assertNotEquals(QUIDAM_TYPE, result);
    }

    @Test
    void givenSameSpeciesType_whenEquals_thenIsEqual() {
        boolean result = A_MERFOLK.equals(new Merfolk());

        assertTrue(result);
    }

    @Test
    void givenDifferentSpeciesType_whenEquals_thenIsNotEqual() {
        boolean result = A_MERFOLK.equals(new Quidam());

        assertFalse(result);
    }
}
