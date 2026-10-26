package ca.ulaval.glo4002.inn.infrastructure.sql;

import java.nio.file.Path;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteTestDatabase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InnDaoTest {

    private static final int A_NIGHT = 3;
    private static final int A_LATER_NIGHT = 4;

    @TempDir
    private Path temporaryDirectory;

    private InnDao dao;

    @BeforeEach
    void setUp() {
        dao = new InnDao(SQLiteTestDatabase.initializedExecutor(temporaryDirectory));
    }

    @Test
    void givenEmptyTable_whenFindCurrentNight_thenReturnsEmpty() {
        Optional<Integer> currentNight = dao.findCurrentNight();

        assertTrue(currentNight.isEmpty());
    }

    @Test
    void givenSavedNight_whenFindCurrentNight_thenReturnsThatNight() {
        dao.saveCurrentNight(A_NIGHT);

        Optional<Integer> currentNight = dao.findCurrentNight();

        assertEquals(Optional.of(A_NIGHT), currentNight);
    }

    @Test
    void givenSavedNight_whenSaveAnotherNight_thenFindCurrentNightReturnsTheLatestOnly() {
        dao.saveCurrentNight(A_NIGHT);

        dao.saveCurrentNight(A_LATER_NIGHT);

        assertEquals(Optional.of(A_LATER_NIGHT), dao.findCurrentNight());
    }
}
