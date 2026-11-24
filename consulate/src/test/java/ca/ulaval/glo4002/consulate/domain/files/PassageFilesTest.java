package ca.ulaval.glo4002.consulate.domain.files;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import ca.ulaval.glo4002.consulate.domain.ArrivalFact;
import ca.ulaval.glo4002.consulate.domain.DepartureFact;
import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.Species;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

import static org.junit.jupiter.api.Assertions.*;

class PassageFilesTest {

    private static final String EXISTENCE_NUMBER_WITH_NO_FILE = "EX-04";

    private static final String AN_EXISTENCE_NUMBER = "EX-01";
    private static final int A_WRONG_VISIT_NUMBER = 3;
    private static final int A_VISIT = 2;
    private static final int FIRST_VISIT = 1;
    private static final int FIRST_HEARING = 1;
    private static final int SECOND_HEARING = 2;
    private static final int SECOND_VISIT = 2;
    private static final int A_MASS_KG = 75;
    private static final int ANOTHER_MASS_KG = 90;
    private static final Piece A_FEE = new Piece(BigDecimal.ZERO);
    private static final Species A_SPECIES = Species.QUIDAM;
    private static final LaneEntryType A_LANE = LaneEntryType.PORTAL;
    private static final PassageFile CORRESPONDING_VISIT_PASSAGE_FILE = new PassageFile(AN_EXISTENCE_NUMBER, A_VISIT,
            HomeDimension.BOUCANIA, 100, A_SPECIES, 45);
    private static final PassageFile CORRESPONDING_CURRENT_PASSAGE_FILE = new PassageFile(AN_EXISTENCE_NUMBER, 6,
            HomeDimension.BOUCANIA, 100, A_SPECIES, 56);

    private PassageFiles passageFiles;

    @BeforeEach
    void setUp() {
        passageFiles = new PassageFiles();
    }

    @Test
    void whenGetCurrentPassageFile_thenReturnsCurrentPassageFile() {
        passageFiles = new PassageFiles(List.of(CORRESPONDING_CURRENT_PASSAGE_FILE));

        PassageFile returnedPassageFile = passageFiles.getCurrentPassageFile(AN_EXISTENCE_NUMBER);

        assertEquals(CORRESPONDING_CURRENT_PASSAGE_FILE, returnedPassageFile);
    }

    @Test
    void givenNoFilesForExistenceNumber_whenGetCurrentPassageFile_thenThrowsException() {
        Executable getCurrentPassageFile = () -> passageFiles.getCurrentPassageFile(EXISTENCE_NUMBER_WITH_NO_FILE);

        assertThrows(PassageFileNotFoundException.class, getCurrentPassageFile);
    }

    @Test
    void givenNoFilesForExistenceNumber_whenGetVisitPassageFile_thenThrowsPassageFileNotFoundException() {
        Executable getPassageFile = () -> passageFiles.getVisitPassageFile(EXISTENCE_NUMBER_WITH_NO_FILE, A_VISIT);

        assertThrows(PassageFileNotFoundException.class, getPassageFile);
    }

    @Test
    void whenGetVisitPassageFile_thenReturnsPassageFile() {
        passageFiles = new PassageFiles(List.of(CORRESPONDING_VISIT_PASSAGE_FILE));

        PassageFile returnedPassageFile = passageFiles.getVisitPassageFile(AN_EXISTENCE_NUMBER, A_VISIT);

        assertEquals(CORRESPONDING_VISIT_PASSAGE_FILE, returnedPassageFile);
    }

    @Test
    void givenInvalidVisitNumber_whenGetVisitPassageFile_thenThrowsException() {
        passageFiles = new PassageFiles(List.of(CORRESPONDING_VISIT_PASSAGE_FILE));

        Executable getPassageFile = () -> passageFiles.getVisitPassageFile(AN_EXISTENCE_NUMBER, A_WRONG_VISIT_NUMBER);

        assertThrows(PassageFileNotFoundException.class, getPassageFile);
    }

    @Test
    void whenGettingReadyFiles_thenOrdersByOpeningHearingAndThenExistenceNumber() {
        PassageFile newestFile = createReadyFile("EX-02", 6);
        PassageFile alphabeticallyLastFile = createReadyFile("EX-99", 5);
        PassageFile alphabeticallyFirstFile = createReadyFile("EX-100", 5);
        passageFiles = new PassageFiles(List.of(newestFile, alphabeticallyLastFile, alphabeticallyFirstFile));

        List<PassageFile> readyFiles = passageFiles.getPassageFilesReadyToBoard(HomeDimension.BOUCANIA, A_LANE);

        assertEquals(
                List.of(alphabeticallyFirstFile, alphabeticallyLastFile, newestFile),
                readyFiles);
    }

    @Test
    void whenGettingReadyFiles_thenExcludesOtherDimensionsAndStatuses() {
        PassageFile readyForBoucania = createReadyFile("EX-01", 1);
        PassageFile readyForSalaria = new PassageFile("EX-02", 1, HomeDimension.SALARIA, 75, A_SPECIES, 1);
        readyForSalaria.markReadyToBoard();
        PassageFile stayingInBoucania = new PassageFile("EX-03", 1, HomeDimension.BOUCANIA, 75, A_SPECIES, 1);
        passageFiles = new PassageFiles(List.of(readyForBoucania, readyForSalaria, stayingInBoucania));

        List<PassageFile> readyFiles = passageFiles.getPassageFilesReadyToBoard(HomeDimension.BOUCANIA, A_LANE);

        assertEquals(List.of(readyForBoucania), readyFiles);
    }

    @Test
    void givenClosedVisit_whenProcessingNewArrival_thenPreservesSpeciesAndLaneOfClosedVisit() {
        ArrivalFact firstArrival = new ArrivalFact(AN_EXISTENCE_NUMBER, HomeDimension.BOUCANIA, A_MASS_KG,
                Species.QUIDAM);
        ArrivalFact secondArrival = new ArrivalFact(AN_EXISTENCE_NUMBER, HomeDimension.BOUCANIA, A_MASS_KG,
                Species.MENHIR);
        passageFiles.processTravellerArrival(firstArrival, FIRST_HEARING);
        passageFiles.getCurrentPassageFile(AN_EXISTENCE_NUMBER)
                .markAsBoarded(FIRST_HEARING, new Piece(BigDecimal.ZERO));

        passageFiles.processTravellerArrival(secondArrival, SECOND_HEARING);

        PassageFile closedVisit = passageFiles.getVisitPassageFile(AN_EXISTENCE_NUMBER, FIRST_VISIT);
        PassageFile currentVisit = passageFiles.getCurrentPassageFile(AN_EXISTENCE_NUMBER);
        assertAll(
                () -> assertEquals(Species.QUIDAM, closedVisit.getSpecies()),
                () -> assertEquals(LaneEntryType.PORTAL, closedVisit.getLaneEntryType()),
                () -> assertEquals(Species.MENHIR, currentVisit.getSpecies()),
                () -> assertEquals(LaneEntryType.CONVOY, currentVisit.getLaneEntryType()));
    }

    @Test
    void givenFileToBoard_whenArrivalChangesSpecies_thenFileWaitsInTheLaneOfTheNewSpecies() {
        passageFiles.processTravellerArrival(new ArrivalFact(AN_EXISTENCE_NUMBER, HomeDimension.BOUCANIA, A_MASS_KG,
                Species.QUIDAM), FIRST_HEARING);
        passageFiles.getCurrentPassageFile(AN_EXISTENCE_NUMBER).markReadyToBoard();

        passageFiles.processTravellerArrival(new ArrivalFact(AN_EXISTENCE_NUMBER, HomeDimension.BOUCANIA, A_MASS_KG,
                Species.PLANTAGENET), SECOND_HEARING);

        PassageFile currentFile = passageFiles.getCurrentPassageFile(AN_EXISTENCE_NUMBER);
        assertAll(
                () -> assertEquals(List.of(),
                        passageFiles.getPassageFilesReadyToBoard(HomeDimension.BOUCANIA, LaneEntryType.PORTAL)),
                () -> assertEquals(List.of(currentFile),
                        passageFiles.getPassageFilesReadyToBoard(HomeDimension.BOUCANIA, LaneEntryType.CURRENT)));
    }

    @Test
    void givenSeveralVisitsOfATraveller_whenRestoringFiles_thenCurrentFileIsTheLastVisit() {
        PassageFile firstVisit = new PassageFile(AN_EXISTENCE_NUMBER, FIRST_VISIT, HomeDimension.BOUCANIA, A_MASS_KG,
                A_SPECIES, FIRST_HEARING);
        PassageFile secondVisit = new PassageFile(AN_EXISTENCE_NUMBER, SECOND_VISIT, HomeDimension.BOUCANIA,
                A_MASS_KG, A_SPECIES, SECOND_HEARING);

        passageFiles = new PassageFiles(List.of(firstVisit, secondVisit));

        assertEquals(secondVisit, passageFiles.getCurrentPassageFile(AN_EXISTENCE_NUMBER));
    }

    @Test
    void whenGettingReadyFiles_thenReturnedListCannotBeModified() {
        List<PassageFile> readyFiles = passageFiles.getPassageFilesReadyToBoard(HomeDimension.BOUCANIA, A_LANE);

        assertThrows(UnsupportedOperationException.class, () -> readyFiles.add(CORRESPONDING_VISIT_PASSAGE_FILE));
    }

    @Test
    void givenNoFileForTraveller_whenProcessingArrival_thenOpensFirstVisit() {
        passageFiles.processTravellerArrival(anArrival(A_MASS_KG), FIRST_HEARING);

        assertEquals(FIRST_VISIT, passageFiles.getCurrentPassageFile(AN_EXISTENCE_NUMBER).getVisit());
    }

    @Test
    void givenClosedFile_whenProcessingArrival_thenOpensNextVisit() {
        passageFiles.processTravellerArrival(anArrival(A_MASS_KG), FIRST_HEARING);
        passageFiles.getCurrentPassageFile(AN_EXISTENCE_NUMBER).markAsBoarded(FIRST_HEARING, A_FEE);

        passageFiles.processTravellerArrival(anArrival(A_MASS_KG), SECOND_HEARING);

        assertEquals(SECOND_VISIT, passageFiles.getCurrentPassageFile(AN_EXISTENCE_NUMBER).getVisit());
    }

    @Test
    void givenClosedFile_whenProcessingArrival_thenNextVisitIsOpenedAtCurrentHearing() {
        passageFiles.processTravellerArrival(anArrival(A_MASS_KG), FIRST_HEARING);
        passageFiles.getCurrentPassageFile(AN_EXISTENCE_NUMBER).markAsBoarded(FIRST_HEARING, A_FEE);

        passageFiles.processTravellerArrival(anArrival(A_MASS_KG), SECOND_HEARING);

        assertEquals(SECOND_HEARING, passageFiles.getCurrentPassageFile(AN_EXISTENCE_NUMBER).getOpenedAtHearing());
    }

    @Test
    void givenOpenFile_whenProcessingArrival_thenNoNewVisitIsOpened() {
        passageFiles.processTravellerArrival(anArrival(A_MASS_KG), FIRST_HEARING);

        passageFiles.processTravellerArrival(anArrival(ANOTHER_MASS_KG), SECOND_HEARING);

        assertEquals(FIRST_VISIT, passageFiles.getCurrentPassageFile(AN_EXISTENCE_NUMBER).getVisit());
    }

    @Test
    void givenFileToBoard_whenProcessingArrival_thenKeepsItsStatus() {
        passageFiles.processTravellerArrival(anArrival(A_MASS_KG), FIRST_HEARING);
        passageFiles.getCurrentPassageFile(AN_EXISTENCE_NUMBER).markReadyToBoard();

        passageFiles.processTravellerArrival(anArrival(ANOTHER_MASS_KG), SECOND_HEARING);

        assertEquals(FileStatus.TO_BOARD, passageFiles.getCurrentPassageFile(AN_EXISTENCE_NUMBER).getStatus());
    }

    @Test
    void givenOpenFile_whenProcessingArrival_thenKeepsItsOpeningHearing() {
        passageFiles.processTravellerArrival(anArrival(A_MASS_KG), FIRST_HEARING);

        passageFiles.processTravellerArrival(anArrival(ANOTHER_MASS_KG), SECOND_HEARING);

        assertEquals(FIRST_HEARING, passageFiles.getCurrentPassageFile(AN_EXISTENCE_NUMBER).getOpenedAtHearing());
    }

    @Test
    void givenOpenFile_whenProcessingArrival_thenUpdatesTravellerMass() {
        passageFiles.processTravellerArrival(anArrival(A_MASS_KG), FIRST_HEARING);

        passageFiles.processTravellerArrival(anArrival(ANOTHER_MASS_KG), SECOND_HEARING);

        assertEquals(ANOTHER_MASS_KG, passageFiles.getCurrentPassageFile(AN_EXISTENCE_NUMBER).getMassKg());
    }

    @Test
    void givenACopy_whenTheTravellerLeavesInTheCopy_thenTheOriginalFileIsStillInStay() {
        passageFiles.processTravellerArrival(anArrival(A_MASS_KG), FIRST_HEARING);
        PassageFiles copy = passageFiles.copy();

        copy.markTravellerAsReadyToBoard(new DepartureFact(AN_EXISTENCE_NUMBER));

        assertEquals(FileStatus.IN_STAY, passageFiles.getCurrentPassageFile(AN_EXISTENCE_NUMBER).getStatus());
    }

    private ArrivalFact anArrival(int massKg) {
        return new ArrivalFact(AN_EXISTENCE_NUMBER, HomeDimension.BOUCANIA, massKg, A_SPECIES);
    }

    private PassageFile createReadyFile(String existenceNumber, int openedAtHearing) {
        PassageFile file = new PassageFile(existenceNumber, 1, HomeDimension.BOUCANIA, 75, A_SPECIES, openedAtHearing);
        file.markReadyToBoard();
        return file;
    }
}
