package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.inn.domain.Inn;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SQLiteInnRepositoryTest {

    private static final int INITIAL_CURRENT_NIGHT = 0;
    private static final int NEXT_CURRENT_NIGHT = 1;
    private static final String DATABASE_FILE_NAME = "inn.db";

    @TempDir
    private Path temporaryDirectory;

    @Test
    void givenNonexistentDatabase_whenRepositoryIsCreated_thenDatabaseFileIsCreated() {
        Path databasePath = databasePath();

        assertFalse(Files.exists(databasePath));

        new SQLiteInnRepository(databasePath);

        assertTrue(Files.exists(databasePath));
    }

    @Test
    void givenEmptyDatabase_whenGetInn_thenInitialCurrentNightIsZero() {
        SQLiteInnRepository repository = new SQLiteInnRepository(databasePath());

        Inn inn = repository.getInn();

        assertEquals(INITIAL_CURRENT_NIGHT, inn.getCurrentNight());
    }

    @Test
    void givenSavedCurrentNight_whenNewRepositoryIsCreated_thenCurrentNightIsStillPresent() {
        Path databasePath = databasePath();
        SQLiteInnRepository repository = new SQLiteInnRepository(databasePath);
        Inn inn = repository.getInn();
        inn.executeNight();

        repository.save(inn);

        SQLiteInnRepository newRepository = new SQLiteInnRepository(databasePath);

        assertEquals(NEXT_CURRENT_NIGHT, newRepository.getInn().getCurrentNight());
    }

    private Path databasePath() {
        return temporaryDirectory.resolve(DATABASE_FILE_NAME);
    }
}
