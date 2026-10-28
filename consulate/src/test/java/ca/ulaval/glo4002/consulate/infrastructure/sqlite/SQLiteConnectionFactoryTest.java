package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SQLiteConnectionFactoryTest {

    private static final String DATABASE_FILE_NAME = "consulate.db";
    private static final String FACT_WITHOUT_NIGHT_LOG_SQL = """
            INSERT INTO night_fact (night, position, type, existence_number) VALUES (99, 0, 'TRAVELLER_LEFT', 'EX-01')
            """;
    private static final String TRAVELLER_WITHOUT_CROSSING_SQL = """
            INSERT INTO last_crossing_traveller (crossing_position, position, existence_number) VALUES (7, 0, 'EX-01')
            """;
    private static final String FOREIGN_KEY_FAILURE = "FOREIGN KEY constraint failed";

    @TempDir
    private Path temporaryDirectory;

    private SQLiteConnectionFactory connectionFactory;

    @BeforeEach
    void setUp() {
        connectionFactory = new SQLiteConnectionFactory(temporaryDirectory.resolve(DATABASE_FILE_NAME));
        new SQLiteDatabaseInitializer(connectionFactory).initialize();
    }

    @Test
    void whenOpeningSeveralConnections_thenEachEnforcesForeignKeys() throws SQLException {
        try (Connection firstConnection = connectionFactory.openConnection();
                Connection secondConnection = connectionFactory.openConnection()) {
            assertEquals(1, foreignKeysSetting(firstConnection));
            assertEquals(1, foreignKeysSetting(secondConnection));
        }
    }

    @Test
    void givenFactWithoutNightLog_whenInserting_thenForeignKeyIsViolated() throws SQLException {
        try (Connection connection = connectionFactory.openConnection();
                Statement statement = connection.createStatement()) {
            SQLException exception = assertThrows(SQLException.class,
                    () -> statement.executeUpdate(FACT_WITHOUT_NIGHT_LOG_SQL));

            assertTrue(exception.getMessage().contains(FOREIGN_KEY_FAILURE), exception.getMessage());
        }
    }

    @Test
    void givenBoardedTravellerWithoutCrossing_whenInserting_thenForeignKeyIsViolated() throws SQLException {
        try (Connection connection = connectionFactory.openConnection();
                Statement statement = connection.createStatement()) {
            SQLException exception = assertThrows(SQLException.class,
                    () -> statement.executeUpdate(TRAVELLER_WITHOUT_CROSSING_SQL));

            assertTrue(exception.getMessage().contains(FOREIGN_KEY_FAILURE), exception.getMessage());
        }
    }

    private int foreignKeysSetting(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery("PRAGMA foreign_keys")) {
            assertTrue(resultSet.next(), "PRAGMA foreign_keys must return a row");
            return resultSet.getInt(1);
        }
    }
}
