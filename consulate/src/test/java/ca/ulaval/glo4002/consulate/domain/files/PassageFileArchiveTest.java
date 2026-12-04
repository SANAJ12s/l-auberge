package ca.ulaval.glo4002.consulate.domain.files;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import ca.ulaval.glo4002.consulate.domain.ArrivalFact;
import ca.ulaval.glo4002.consulate.domain.DepartureFact;
import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.species.Menhir;
import ca.ulaval.glo4002.consulate.domain.species.Plantagenet;
import ca.ulaval.glo4002.consulate.domain.species.Quidam;
import ca.ulaval.glo4002.consulate.domain.species.Species;

import static org.junit.jupiter.api.Assertions.*;

class PassageFileArchiveTest {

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
    private static final Species A_SPECIES = new Quidam();
    private static final Species ANOTHER_SPECIES = new Menhir();
    private static final Species A_CURRENT_SPECIES = new Plantagenet();
    private static final LaneEntryType A_LANE = LaneEntryType.PORTAL;
    private static final PassageFile CORRESPONDING_VISIT_PASSAGE_FILE = new PassageFile(AN_EXISTENCE_NUMBER, A_VISIT,
            HomeDimension.BOUCANIA, 100, A_SPECIES, 45);
    private static final PassageFile CORRESPONDING_CURRENT_PASSAGE_FILE = new PassageFile(AN_EXISTENCE_NUMBER, 6,
            HomeDimension.BOUCANIA, 100, A_SPECIES, 56);

    private PassageFileArchive passageFileArchive;

    @BeforeEach
    void setUp() {
        passageFileArchive = new PassageFileArchive();
    }

    @Test
    void whenGetCurrentPassageFile_thenReturnsCurrentPassageFile() {
        passageFileArchive = new PassageFileArchive(List.of(CORRESPONDING_CURRENT_PASSAGE_FILE));

        PassageFile returnedPassageFile = passageFileArchive.getCurrentPassageFile(AN_EXISTENCE_NUMBER);

        assertEquals(CORRESPONDING_CURRENT_PASSAGE_FILE, returnedPassageFile);
    }

    @Test
    void givenNoFilesForExistenceNumber_whenGetCurrentPassageFile_thenThrowsException() {
        Executable getCurrentPassageFile = () -> passageFileArchive
                .getCurrentPassageFile(EXISTENCE_NUMBER_WITH_NO_FILE);

        assertThrows(PassageFileNotFoundException.class, getCurrentPassageFile);
    }

    @Test
    void givenNoFilesForExistenceNumber_whenGetVisitPassageFile_thenThrowsPassageFileNotFoundException() {
        Executable getPassageFile = () -> passageFileArchive.getVisitPassageFile(EXISTENCE_NUMBER_WITH_NO_FILE,
                A_VISIT);

        assertThrows(PassageFileNotFoundException.class, getPassageFile);
    }

    @Test
    void whenGetVisitPassageFile_thenReturnsPassageFile() {
        passageFileArchive = new PassageFileArchive(List.of(CORRESPONDING_VISIT_PASSAGE_FILE));

        PassageFile returnedPassageFile = passageFileArchive.getVisitPassageFile(AN_EXISTENCE_NUMBER, A_VISIT);

        assertEquals(CORRESPONDING_VISIT_PASSAGE_FILE, returnedPassageFile);
    }

    @Test
    void givenInvalidVisitNumber_whenGetVisitPassageFile_thenThrowsException() {
        passageFileArchive = new PassageFileArchive(List.of(CORRESPONDING_VISIT_PASSAGE_FILE));

        Executable getPassageFile = () -> passageFileArchive.getVisitPassageFile(AN_EXISTENCE_NUMBER,
                A_WRONG_VISIT_NUMBER);

        assertThrows(PassageFileNotFoundException.class, getPassageFile);
    }

    @Test
    void whenGettingReadyFiles_thenOrdersByOpeningHearingAndThenExistenceNumber() {
        PassageFile newestFile = createReadyFile("EX-02", 6);
        PassageFile alphabeticallyLastFile = createReadyFile("EX-99", 5);
        PassageFile alphabeticallyFirstFile = createReadyFile("EX-100", 5);
        passageFileArchive = new PassageFileArchive(
                List.of(newestFile, alphabeticallyLastFile, alphabeticallyFirstFile));

        List<PassageFile> readyFiles = passageFileArchive.getPassageFilesReadyToBoard(HomeDimension.BOUCANIA, A_LANE);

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
        passageFileArchive = new PassageFileArchive(List.of(readyForBoucania, readyForSalaria, stayingInBoucania));

        List<PassageFile> readyFiles = passageFileArchive.getPassageFilesReadyToBoard(HomeDimension.BOUCANIA, A_LANE);

        assertEquals(List.of(readyForBoucania), readyFiles);
    }

    @Test
    void givenClosedVisit_whenProcessingNewArrival_thenPreservesSpeciesAndLaneOfClosedVisit() {
        ArrivalFact firstArrival = new ArrivalFact(AN_EXISTENCE_NUMBER, HomeDimension.BOUCANIA, A_MASS_KG,
                A_SPECIES);
        ArrivalFact secondArrival = new ArrivalFact(AN_EXISTENCE_NUMBER, HomeDimension.BOUCANIA, A_MASS_KG,
                ANOTHER_SPECIES);
        passageFileArchive.processTravellerArrival(firstArrival, FIRST_HEARING);
        passageFileArchive.getCurrentPassageFile(AN_EXISTENCE_NUMBER)
                .markAsBoarded(FIRST_HEARING, new Piece(BigDecimal.ZERO));

        passageFileArchive.processTravellerArrival(secondArrival, SECOND_HEARING);

        PassageFile closedVisit = passageFileArchive.getVisitPassageFile(AN_EXISTENCE_NUMBER, FIRST_VISIT);
        PassageFile currentVisit = passageFileArchive.getCurrentPassageFile(AN_EXISTENCE_NUMBER);
        assertAll(
                () -> assertEquals(A_SPECIES, closedVisit.getSpecies()),
                () -> assertEquals(LaneEntryType.PORTAL, closedVisit.getLaneEntryType()),
                () -> assertEquals(ANOTHER_SPECIES, currentVisit.getSpecies()),
                () -> assertEquals(LaneEntryType.CONVOY, currentVisit.getLaneEntryType()));
    }

    @Test
    void givenFileToBoard_whenArrivalChangesSpecies_thenFileWaitsInTheLaneOfTheNewSpecies() {
        passageFileArchive.processTravellerArrival(
                new ArrivalFact(AN_EXISTENCE_NUMBER, HomeDimension.BOUCANIA, A_MASS_KG, A_SPECIES),
                FIRST_HEARING);
        passageFileArchive.getCurrentPassageFile(AN_EXISTENCE_NUMBER).markReadyToBoard();

        passageFileArchive.processTravellerArrival(
                new ArrivalFact(AN_EXISTENCE_NUMBER, HomeDimension.BOUCANIA, A_MASS_KG, A_CURRENT_SPECIES),
                SECOND_HEARING);

        PassageFile currentFile = passageFileArchive.getCurrentPassageFile(AN_EXISTENCE_NUMBER);
        assertAll(
                () -> assertEquals(List.of(),
                        passageFileArchive.getPassageFilesReadyToBoard(HomeDimension.BOUCANIA, LaneEntryType.PORTAL)),
                () -> assertEquals(List.of(currentFile),
                        passageFileArchive.getPassageFilesReadyToBoard(HomeDimension.BOUCANIA, LaneEntryType.CURRENT)));
    }

    @Test
    void givenSeveralVisitsOfATraveller_whenRestoringFiles_thenCurrentFileIsTheLastVisit() {
        PassageFile firstVisit = new PassageFile(AN_EXISTENCE_NUMBER, FIRST_VISIT, HomeDimension.BOUCANIA, A_MASS_KG,
                A_SPECIES, FIRST_HEARING);
        PassageFile secondVisit = new PassageFile(AN_EXISTENCE_NUMBER, SECOND_VISIT, HomeDimension.BOUCANIA,
                A_MASS_KG, A_SPECIES, SECOND_HEARING);

        passageFileArchive = new PassageFileArchive(List.of(firstVisit, secondVisit));

        assertEquals(secondVisit, passageFileArchive.getCurrentPassageFile(AN_EXISTENCE_NUMBER));
    }

    @Test
    void whenGettingReadyFiles_thenReturnedListCannotBeModified() {
        List<PassageFile> readyFiles = passageFileArchive.getPassageFilesReadyToBoard(HomeDimension.BOUCANIA, A_LANE);

        assertThrows(UnsupportedOperationException.class, () -> readyFiles.add(CORRESPONDING_VISIT_PASSAGE_FILE));
    }

    @Test
    void givenNoFileForTraveller_whenProcessingArrival_thenOpensFirstVisit() {
        passageFileArchive.processTravellerArrival(anArrival(A_MASS_KG), FIRST_HEARING);

        assertEquals(FIRST_VISIT, passageFileArchive.getCurrentPassageFile(AN_EXISTENCE_NUMBER).getVisit());
    }

    @Test
    void givenClosedFile_whenProcessingArrival_thenOpensNextVisit() {
        passageFileArchive.processTravellerArrival(anArrival(A_MASS_KG), FIRST_HEARING);
        passageFileArchive.getCurrentPassageFile(AN_EXISTENCE_NUMBER).markAsBoarded(FIRST_HEARING, A_FEE);

        passageFileArchive.processTravellerArrival(anArrival(A_MASS_KG), SECOND_HEARING);

        assertEquals(SECOND_VISIT, passageFileArchive.getCurrentPassageFile(AN_EXISTENCE_NUMBER).getVisit());
    }

    @Test
    void givenClosedFile_whenProcessingArrival_thenNextVisitIsOpenedAtCurrentHearing() {
        passageFileArchive.processTravellerArrival(anArrival(A_MASS_KG), FIRST_HEARING);
        passageFileArchive.getCurrentPassageFile(AN_EXISTENCE_NUMBER).markAsBoarded(FIRST_HEARING, A_FEE);

        passageFileArchive.processTravellerArrival(anArrival(A_MASS_KG), SECOND_HEARING);

        assertEquals(SECOND_HEARING,
                passageFileArchive.getCurrentPassageFile(AN_EXISTENCE_NUMBER).getOpenedAtHearing());
    }

    @Test
    void givenOpenFile_whenProcessingArrival_thenNoNewVisitIsOpened() {
        passageFileArchive.processTravellerArrival(anArrival(A_MASS_KG), FIRST_HEARING);

        passageFileArchive.processTravellerArrival(anArrival(ANOTHER_MASS_KG), SECOND_HEARING);

        assertEquals(FIRST_VISIT, passageFileArchive.getCurrentPassageFile(AN_EXISTENCE_NUMBER).getVisit());
    }

    @Test
    void givenFileToBoard_whenProcessingArrival_thenKeepsItsStatus() {
        passageFileArchive.processTravellerArrival(anArrival(A_MASS_KG), FIRST_HEARING);
        passageFileArchive.getCurrentPassageFile(AN_EXISTENCE_NUMBER).markReadyToBoard();

        passageFileArchive.processTravellerArrival(anArrival(ANOTHER_MASS_KG), SECOND_HEARING);

        assertEquals(FileStatus.TO_BOARD, passageFileArchive.getCurrentPassageFile(AN_EXISTENCE_NUMBER).getStatus());
    }

    @Test
    void givenOpenFile_whenProcessingArrival_thenKeepsItsOpeningHearing() {
        passageFileArchive.processTravellerArrival(anArrival(A_MASS_KG), FIRST_HEARING);

        passageFileArchive.processTravellerArrival(anArrival(ANOTHER_MASS_KG), SECOND_HEARING);

        assertEquals(FIRST_HEARING, passageFileArchive.getCurrentPassageFile(AN_EXISTENCE_NUMBER).getOpenedAtHearing());
    }

    @Test
    void givenOpenFile_whenProcessingArrival_thenUpdatesTravellerMass() {
        passageFileArchive.processTravellerArrival(anArrival(A_MASS_KG), FIRST_HEARING);

        passageFileArchive.processTravellerArrival(anArrival(ANOTHER_MASS_KG), SECOND_HEARING);

        assertEquals(ANOTHER_MASS_KG, passageFileArchive.getCurrentPassageFile(AN_EXISTENCE_NUMBER).getMassKg());
    }

    @Test
    void givenACopy_whenTheTravellerLeavesInTheCopy_thenTheOriginalFileIsStillInStay() {
        passageFileArchive.processTravellerArrival(anArrival(A_MASS_KG), FIRST_HEARING);
        PassageFileArchive copy = passageFileArchive.copy();

        copy.markTravellerAsReadyToBoard(new DepartureFact(AN_EXISTENCE_NUMBER));

        assertEquals(FileStatus.IN_STAY, passageFileArchive.getCurrentPassageFile(AN_EXISTENCE_NUMBER).getStatus());
    }

    @Test
    void givenNoFileForTraveller_whenMarkingReadyToBoard_thenDoesNothing() {
        passageFileArchive.markTravellerAsReadyToBoard(new DepartureFact(EXISTENCE_NUMBER_WITH_NO_FILE));

        assertTrue(passageFileArchive.getAllPassageFiles().isEmpty());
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
