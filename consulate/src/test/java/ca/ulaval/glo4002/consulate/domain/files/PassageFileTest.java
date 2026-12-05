package ca.ulaval.glo4002.consulate.domain.files;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.species.*;

import static org.junit.jupiter.api.Assertions.*;

class PassageFileTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-01";
    private static final int A_VISIT = 1;
    private static final int A_MASS_KG = 75;
    private static final int AN_OPENING_HEARING = 1;
    private static final Species A_SPECIES = new Quidam();
    private static final PassageFile SMALLER_VISIT_FILE = new PassageFile("test", 2, HomeDimension.BOUCANIA, 100,
            A_SPECIES, 45);
    private static final PassageFile BIGGER_VISIT_FILE = new PassageFile("test", 5, HomeDimension.BOUCANIA, 100,
            A_SPECIES, 45);
    private static final int LESSER_THAN = -1;
    private static final int A_BOARDING_HEARING = 4;
    private static final Piece A_FEE = new Piece(new BigDecimal("33.33"));

    @Test
    void whenComparingTwoFiles_thenFileWithSmallerVisitIsInferiorToTheOther() {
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
                () -> assertEquals(LaneEntryType.PORTAL,
                        new Quidam().getLaneEntryType()),
                () -> assertEquals(LaneEntryType.PORTAL,
                        new Pyrophore().getLaneEntryType()),
                () -> assertEquals(LaneEntryType.CURRENT,
                        new Plantagenet().getLaneEntryType()),
                () -> assertEquals(LaneEntryType.CURRENT,
                        new Merfolk().getLaneEntryType()),
                () -> assertEquals(LaneEntryType.CONVOY,
                        new Menhir().getLaneEntryType()));
    }

    @Test
    void givenFileToBoardOfSameDimensionAndLane_whenCheckingIfReadyToBoard_thenTrue() {
        PassageFile file = createPassageFile(A_SPECIES);
        file.markReadyToBoard();

        assertTrue(file.isReadyToBoard(HomeDimension.SALARIA, LaneEntryType.PORTAL));
    }

    @Test
    void givenFileInStay_whenCheckingIfReadyToBoard_thenFalse() {
        PassageFile file = createPassageFile(A_SPECIES);

        assertFalse(file.isReadyToBoard(HomeDimension.SALARIA, LaneEntryType.PORTAL));
    }

    @Test
    void givenFileToBoardOfAnotherDimension_whenCheckingIfReadyToBoard_thenFalse() {
        PassageFile file = createPassageFile(A_SPECIES);
        file.markReadyToBoard();

        assertFalse(file.isReadyToBoard(HomeDimension.BOUCANIA, LaneEntryType.PORTAL));
    }

    @Test
    void givenFileToBoardOfAnotherLane_whenCheckingIfReadyToBoard_thenFalse() {
        PassageFile file = createPassageFile(A_SPECIES);
        file.markReadyToBoard();

        assertFalse(file.isReadyToBoard(HomeDimension.SALARIA, LaneEntryType.CONVOY));
    }

    @Test
    void givenNewFile_whenCheckingIfClosed_thenFalse() {
        PassageFile file = createPassageFile(A_SPECIES);

        assertFalse(file.isClosed());
    }

    @Test
    void givenBoardedFile_whenCheckingIfClosed_thenTrue() {
        PassageFile file = createPassageFile(A_SPECIES);
        file.markAsBoarded(A_BOARDING_HEARING, A_FEE);

        assertTrue(file.isClosed());
    }

    @Test
    void givenFileInStay_whenMarkingReadyToBoard_thenStatusIsToBoard() {
        PassageFile file = createPassageFile(A_SPECIES);

        file.markReadyToBoard();

        assertEquals(FileStatus.TO_BOARD, file.getStatus());
    }

    @Test
    void givenClosedFile_whenMarkingReadyToBoard_thenStaysClosed() {
        PassageFile file = createPassageFile(A_SPECIES);
        file.markAsBoarded(A_BOARDING_HEARING, A_FEE);

        file.markReadyToBoard();

        assertEquals(FileStatus.CLOSED, file.getStatus());
    }

    @Test
    void givenACopy_whenBoardingTheCopy_thenTheOriginalStaysOpen() {
        PassageFile file = createPassageFile(A_SPECIES);
        PassageFile copy = file.copy();

        copy.markAsBoarded(A_BOARDING_HEARING, A_FEE);

        assertFalse(file.isClosed());
    }

    @Test
    void givenOpenFile_whenUpdatingSpecies_thenLaneFollowsTheNewSpecies() {
        Species menhir = new Menhir();

        PassageFile file = createPassageFile(A_SPECIES);

        file.updateTravellerInformation(HomeDimension.SALARIA, A_MASS_KG, menhir);

        assertAll(
                () -> assertEquals(SpeciesType.MENHIR, file.getSpecies().type()),
                () -> assertEquals(LaneEntryType.CONVOY, file.getLaneEntryType()));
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
