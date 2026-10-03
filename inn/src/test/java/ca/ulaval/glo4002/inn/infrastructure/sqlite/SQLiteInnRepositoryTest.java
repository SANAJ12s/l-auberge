package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.inn.domain.Inn;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SQLiteInnRepositoryTest {

    private static final int INITIAL_CURRENT_NIGHT = 0;
    private static final int INN_ID = 1;
    private static final int NEXT_CURRENT_NIGHT = 1;
    private static final String DATABASE_FILE_NAME = "inn.db";
    private static final String TABLE_NAME = "inn";
    private static final String TABLE_EXISTS_SQL = "SELECT name FROM sqlite_master WHERE type = 'table' AND name = ?";
    private static final String SELECT_CURRENT_NIGHT_SQL = "SELECT current_night FROM inn WHERE id = ?";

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
    void whenRepositoryIsCreated_thenSchemaIsCreated() throws SQLException {
        Path databasePath = databasePath();

        new SQLiteInnRepository(databasePath);

        assertTrue(tableExists(databasePath));
    }

    @Test
    void givenEmptyDatabase_whenGetInn_thenInitialCurrentNightIsZero() {
        SQLiteInnRepository repository = new SQLiteInnRepository(databasePath());

        assertEquals(INITIAL_CURRENT_NIGHT, repository.getInn().getCurrentNight());
    }

    @Test
    void whenSave_thenCurrentNightIsPersisted() throws SQLException {
        Path databasePath = databasePath();
        SQLiteInnRepository repository = new SQLiteInnRepository(databasePath);
        Inn inn = repository.getInn();
        inn.executeNight();

        repository.save(inn);

        assertEquals(NEXT_CURRENT_NIGHT, findCurrentNight(databasePath));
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

    private boolean tableExists(Path databasePath) throws SQLException {
        try (Connection connection = new SQLiteConnectionFactory(databasePath).openConnection();
                PreparedStatement statement = connection.prepareStatement(TABLE_EXISTS_SQL)) {
            statement.setString(1, TABLE_NAME);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private int findCurrentNight(Path databasePath) throws SQLException {
        try (Connection connection = new SQLiteConnectionFactory(databasePath).openConnection();
                PreparedStatement statement = connection.prepareStatement(SELECT_CURRENT_NIGHT_SQL)) {
            statement.setInt(1, INN_ID);

            try (ResultSet resultSet = statement.executeQuery()) {
                assertTrue(resultSet.next());
                return resultSet.getInt("current_night");
            }
        }
    }
}
