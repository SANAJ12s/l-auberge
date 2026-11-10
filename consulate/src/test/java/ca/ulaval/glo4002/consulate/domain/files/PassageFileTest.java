package ca.ulaval.glo4002.consulate.domain.files;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.Species;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

import static org.junit.jupiter.api.Assertions.*;

class PassageFileTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-01";
    private static final int A_VISIT = 1;
    private static final int A_MASS_KG = 75;
    private static final int AN_OPENING_HEARING = 1;
    private static final Species A_SPECIES = Species.QUIDAM;
    private static final PassageFile SMALLER_VISIT_FILE = new PassageFile("test", 2, HomeDimension.BOUCANIA, 100,
            A_SPECIES, 45);
    private static final PassageFile BIGGER_VISIT_FILE = new PassageFile("test", 5, HomeDimension.BOUCANIA, 100,
            A_SPECIES, 45);
    private static final int LESSER_THAN = -1;

    @Test
    void whenComparingTwoFiles_thenFileWithSmallerVisitInInferiorToTheOther() {
        assertEquals(LESSER_THAN, SMALLER_VISIT_FILE.compareTo(BIGGER_VISIT_FILE));
    }

    @Test
    void whenMarkingFileAsBoarded_thenClosesFileWithHearingAndExactFee() {
        PassageFile file = new PassageFile(
                AN_EXISTENCE_NUMBER,
                A_VISIT,
                HomeDimension.SALARIA,
                A_MASS_KG,
                A_SPECIES,
                AN_OPENING_HEARING);
        Piece fee = new Piece(new BigDecimal("33.33"));

        file.markAsBoarded(4, fee);

        assertAll(
                () -> assertEquals(FileStatus.CLOSED, file.getStatus()),
                () -> assertEquals(4, file.getBoardedAtHearing()),
                () -> assertEquals(fee, file.getFeePaid()));
    }

    @Test
    void whenGettingLaneEntryType_thenDerivesItFromSpecies() {
        assertAll(
                () -> assertEquals(LaneEntryType.PORTAL, createPassageFile(Species.QUIDAM).getLaneEntryType()),
                () -> assertEquals(LaneEntryType.PORTAL, createPassageFile(Species.PYROPHORE).getLaneEntryType()),
                () -> assertEquals(LaneEntryType.CURRENT, createPassageFile(Species.PLANTAGENET).getLaneEntryType()),
                () -> assertEquals(LaneEntryType.CURRENT, createPassageFile(Species.MERFOLK).getLaneEntryType()),
                () -> assertEquals(LaneEntryType.CONVOY, createPassageFile(Species.MENHIR).getLaneEntryType()));
    }

    private PassageFile createPassageFile(Species species) {
        return new PassageFile(
                AN_EXISTENCE_NUMBER,
                A_VISIT,
                HomeDimension.SALARIA,
                A_MASS_KG,
                species,
                AN_OPENING_HEARING);
    }
}
