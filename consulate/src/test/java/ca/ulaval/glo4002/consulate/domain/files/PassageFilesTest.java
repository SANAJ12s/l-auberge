package ca.ulaval.glo4002.consulate.domain.files;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;

import static org.junit.jupiter.api.Assertions.*;

class PassageFilesTest {

    private static final String EXISTENCE_NUMBER_WITH_NO_FILE = "EX-04";

    private static final String AN_EXISTENCE_NUMBER = "EX-01";
    private static final int A_WRONG_VISIT_NUMBER = 3;
    private static final int A_VISIT = 2;
    private static final PassageFile CORRESPONDING_VISIT_PASSAGE_FILE = new PassageFile(AN_EXISTENCE_NUMBER, A_VISIT,
            HomeDimension.BOUCANIA, 100, 45);
    private static final PassageFile CORRESPONDING_CURRENT_PASSAGE_FILE = new PassageFile(AN_EXISTENCE_NUMBER, 6,
            HomeDimension.BOUCANIA, 100, 56);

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
}
