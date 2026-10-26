package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.inn.infrastructure.sql.SqlStatementExecutor;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SQLiteSchemaInitializerTest {

    private static final String DATABASE_FILE_NAME = "inn.db";
    private static final String SELECT_TABLE_NAMES_SQL = "SELECT name FROM sqlite_master WHERE type = 'table'"
            + " AND name NOT LIKE 'sqlite_%' ORDER BY name";
    private static final String NAME_COLUMN = "name";
    private static final List<String> EXPECTED_TABLES = List.of("food_reserves", "inn", "occupants",
            "processed_orders", "rejected_rooms", "rooms", "shipments", "stays", "subscriptions", "travellers");

    @TempDir
    private Path temporaryDirectory;

    private SqlStatementExecutor executor;
    private SQLiteSchemaInitializer initializer;

    @BeforeEach
    void setUp() {
        Path databasePath = temporaryDirectory.resolve(DATABASE_FILE_NAME);
        executor = new SqlStatementExecutor(SQLiteDataSourceFactory.create(databasePath));
        initializer = new SQLiteSchemaInitializer(executor);
    }

    @Test
    void whenInitialize_thenAllTablesExist() {
        initializer.initialize();

        List<String> tables = executor.query(SELECT_TABLE_NAMES_SQL, resultSet -> resultSet.getString(NAME_COLUMN));

        assertEquals(EXPECTED_TABLES, tables);
    }

    @Test
    void givenInitializedDatabase_whenInitializeAgain_thenDoesNotThrow() {
        initializer.initialize();

        assertDoesNotThrow(initializer::initialize);
    }
}
