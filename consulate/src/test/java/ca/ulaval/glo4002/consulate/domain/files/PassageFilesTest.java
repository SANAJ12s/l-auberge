package ca.ulaval.glo4002.consulate.domain.files;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import ca.ulaval.glo4002.consulate.domain.Species;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

import static org.junit.jupiter.api.Assertions.*;

class PassageFilesTest {

    private static final String EXISTENCE_NUMBER_WITH_NO_FILE = "EX-04";

    private static final String AN_EXISTENCE_NUMBER = "EX-01";
    private static final int A_WRONG_VISIT_NUMBER = 3;
    private static final int A_VISIT = 2;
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
        passageFiles.put(AN_EXISTENCE_NUMBER, List.of(CORRESPONDING_CURRENT_PASSAGE_FILE));

        PassageFile returnedPassageFile = passageFiles.getCurrentPassageFile(AN_EXISTENCE_NUMBER);

        assertEquals(CORRESPONDING_CURRENT_PASSAGE_FILE, returnedPassageFile);
    }

    @Test
    void givenNoFilesForExistenceNumber_whenGetCurrentPassageFile_thenThrowsException() {
        Executable getCurrentPassageFile = () -> passageFiles.getCurrentPassageFile(EXISTENCE_NUMBER_WITH_NO_FILE);

        assertThrows(FileNotFoundException.class, getCurrentPassageFile);
    }

    @Test
    void givenNoFilesForExistenceNumber_whenGetVisitPassageFile_thenThrowsFileNotFoundException() {
        Executable getPassageFile = () -> passageFiles.getVisitPassageFile(EXISTENCE_NUMBER_WITH_NO_FILE, A_VISIT);

        assertThrows(FileNotFoundException.class, getPassageFile);
    }

    @Test
    void whenGetVisitPassageFile_thenReturnsPassageFile() {
        passageFiles.put(AN_EXISTENCE_NUMBER, List.of(CORRESPONDING_VISIT_PASSAGE_FILE));

        PassageFile returnedPassageFile = passageFiles.getVisitPassageFile(AN_EXISTENCE_NUMBER, A_VISIT);

        assertEquals(CORRESPONDING_VISIT_PASSAGE_FILE, returnedPassageFile);
    }

    @Test
    void givenInvalidVisitNumber_whenGetVisitPassageFile_thenThrowsException() {
        passageFiles.put(AN_EXISTENCE_NUMBER, List.of(CORRESPONDING_VISIT_PASSAGE_FILE));

        Executable getPassageFile = () -> passageFiles.getVisitPassageFile(AN_EXISTENCE_NUMBER, A_WRONG_VISIT_NUMBER);

        assertThrows(FileNotFoundException.class, getPassageFile);
    }

    @Test
    void whenGettingReadyFiles_thenOrdersByOpeningHearingAndThenExistenceNumber() {
        PassageFile newestFile = createReadyFile("EX-02", 6);
        PassageFile alphabeticallyLastFile = createReadyFile("EX-99", 5);
        PassageFile alphabeticallyFirstFile = createReadyFile("EX-100", 5);
        passageFiles.put(newestFile.getExistenceNumber(), List.of(newestFile));
        passageFiles.put(alphabeticallyLastFile.getExistenceNumber(), List.of(alphabeticallyLastFile));
        passageFiles.put(alphabeticallyFirstFile.getExistenceNumber(), List.of(alphabeticallyFirstFile));

        List<PassageFile> readyFiles = passageFiles.getPassageFilesReadyToBoard(HomeDimension.BOUCANIA, A_LANE);

        assertEquals(
                List.of(alphabeticallyFirstFile, alphabeticallyLastFile, newestFile),
                readyFiles);
    }

    @Test
    void whenGettingReadyFiles_thenExcludesOtherDimensionsAndStatuses() {
        PassageFile readyForBoucania = createReadyFile("EX-01", 1);
        PassageFile readyForSalaria = new PassageFile("EX-02", 1, HomeDimension.SALARIA, 75, A_SPECIES, 1);
        readyForSalaria.changeStatus(FileStatus.TO_BOARD);
        PassageFile stayingInBoucania = new PassageFile("EX-03", 1, HomeDimension.BOUCANIA, 75, A_SPECIES, 1);
        passageFiles.put(readyForBoucania.getExistenceNumber(), List.of(readyForBoucania));
        passageFiles.put(readyForSalaria.getExistenceNumber(), List.of(readyForSalaria));
        passageFiles.put(stayingInBoucania.getExistenceNumber(), List.of(stayingInBoucania));

        List<PassageFile> readyFiles = passageFiles.getPassageFilesReadyToBoard(HomeDimension.BOUCANIA, A_LANE);

        assertEquals(List.of(readyForBoucania), readyFiles);
    }

    private PassageFile createReadyFile(String existenceNumber, int openedAtHearing) {
        PassageFile file = new PassageFile(existenceNumber, 1, HomeDimension.BOUCANIA, 75, A_SPECIES, openedAtHearing);
        file.changeStatus(FileStatus.TO_BOARD);
        return file;
    }
}
