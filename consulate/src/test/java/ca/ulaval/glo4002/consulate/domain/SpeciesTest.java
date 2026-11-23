package ca.ulaval.glo4002.consulate.domain;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SpeciesTest {

    private static final String A_VALID_SPECIES_NAME = "QUIDAM";
    private static final String A_LOWERCASE_SPECIES_NAME = "plantagenet";
    private static final String A_MIXED_CASE_SPECIES_NAME = "MeRfOlK";
    private static final String AN_UNKNOWN_SPECIES_NAME = "DRAGON";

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

    @Test
    void whenConvertingMixedCaseString_thenReturnsSameSpeciesInstance() {
        assertSame(Species.MERFOLK, Species.fromString(A_MIXED_CASE_SPECIES_NAME));
    }

    @Test
    void whenConvertingUnknownString_thenReturnsNull() {
        assertNull(Species.fromString(AN_UNKNOWN_SPECIES_NAME));
    }

    @Test
    void whenConvertingNullString_thenReturnsNull() {
        assertNull(Species.fromString(null));
    }

    @Test
    void whenGettingSpeciesByExactName_thenReturnsSameSpeciesInstance() {
        assertAll(
                () -> assertSame(Species.QUIDAM, Species.valueOf("QUIDAM")),
                () -> assertSame(Species.PYROPHORE, Species.valueOf("PYROPHORE")),
                () -> assertSame(Species.PLANTAGENET, Species.valueOf("PLANTAGENET")),
                () -> assertSame(Species.MERFOLK, Species.valueOf("MERFOLK")),
                () -> assertSame(Species.MENHIR, Species.valueOf("MENHIR")));
    }

    @Test
    void whenGettingSpeciesByLowercaseName_thenThrowsLikeEnumValueOf() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> Species.valueOf(A_LOWERCASE_SPECIES_NAME));

        assertEquals("No enum constant ca.ulaval.glo4002.consulate.domain.Species.plantagenet",
                exception.getMessage());
    }

    @Test
    void whenGettingSpeciesByUnknownName_thenThrowsLikeEnumValueOf() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> Species.valueOf(AN_UNKNOWN_SPECIES_NAME));

        assertEquals("No enum constant ca.ulaval.glo4002.consulate.domain.Species.DRAGON", exception.getMessage());
    }

    @Test
    void whenGettingSpeciesByNullName_thenThrowsLikeEnumValueOf() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> Species.valueOf(null));

        assertEquals("Name is null", exception.getMessage());
    }

    @Test
    void whenGettingNameAndString_thenBothAreTheUppercaseSpeciesName() {
        assertAll(
                () -> assertEquals("QUIDAM", Species.QUIDAM.name()),
                () -> assertEquals("PYROPHORE", Species.PYROPHORE.name()),
                () -> assertEquals("PLANTAGENET", Species.PLANTAGENET.name()),
                () -> assertEquals("MERFOLK", Species.MERFOLK.name()),
                () -> assertEquals("MENHIR", Species.MENHIR.name()),
                () -> assertEquals("QUIDAM", Species.QUIDAM.toString()),
                () -> assertEquals("PYROPHORE", Species.PYROPHORE.toString()),
                () -> assertEquals("PLANTAGENET", Species.PLANTAGENET.toString()),
                () -> assertEquals("MERFOLK", Species.MERFOLK.toString()),
                () -> assertEquals("MENHIR", Species.MENHIR.toString()));
    }
}
