package ca.ulaval.glo4002.inn.infrastructure.sql;

import java.nio.file.Path;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDataSourceFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlStatementExecutorTest {

    private static final String DATABASE_FILE_NAME = "inn.db";
    private static final String CREATE_TABLE_SQL = "CREATE TABLE things (name TEXT NOT NULL, size INTEGER)";
    private static final String INSERT_SQL = "INSERT INTO things (name, size) VALUES (?, ?)";
    private static final String SELECT_ALL_SQL = "SELECT name, size FROM things ORDER BY rowid";
    private static final String DELETE_ALL_SQL = "DELETE FROM things";
    private static final String INVALID_SQL = "SELECT nothing FROM nowhere";
    private static final ThingRow A_ROW = new ThingRow("hammer", 3);
    private static final ThingRow ANOTHER_ROW = new ThingRow("anvil", 40);
    private static final RowReader<ThingRow> THING_READER = SqlStatementExecutorTest::readRow;
    private static final RowBinder<ThingRow> THING_BINDER = SqlStatementExecutorTest::bindRow;

    @TempDir
    private Path temporaryDirectory;

    private SqlStatementExecutor executor;

    @BeforeEach
    void setUp() {
        Path databasePath = temporaryDirectory.resolve(DATABASE_FILE_NAME);
        executor = new SqlStatementExecutor(SQLiteDataSourceFactory.create(databasePath));
        executor.update(CREATE_TABLE_SQL);
    }

    @Test
    void givenNoRows_whenQuery_thenReturnsEmptyList() {
        List<ThingRow> rows = executor.query(SELECT_ALL_SQL, THING_READER);

        assertTrue(rows.isEmpty());
    }

    @Test
    void givenRowsInsertedWithInsertAll_whenQuery_thenReturnsThemInInsertionOrder() {
        executor.insertAll(INSERT_SQL, List.of(A_ROW, ANOTHER_ROW), THING_BINDER);

        List<ThingRow> rows = executor.query(SELECT_ALL_SQL, THING_READER);

        assertEquals(List.of(A_ROW, ANOTHER_ROW), rows);
    }

    @Test
    void givenInsertedRows_whenUpdateDeletesThem_thenQueryReturnsEmptyList() {
        executor.insertAll(INSERT_SQL, List.of(A_ROW, ANOTHER_ROW), THING_BINDER);

        executor.update(DELETE_ALL_SQL);

        assertTrue(executor.query(SELECT_ALL_SQL, THING_READER).isEmpty());
    }

    @Test
    void givenInvalidSql_whenQuery_thenThrowsSqlAccessException() {
        assertThrows(SqlAccessException.class, () -> executor.query(INVALID_SQL, THING_READER));
    }

    @Test
    void givenInvalidSql_whenUpdate_thenThrowsSqlAccessException() {
        assertThrows(SqlAccessException.class, () -> executor.update(INVALID_SQL));
    }

    @Test
    void givenInvalidSql_whenInsertAll_thenThrowsSqlAccessException() {
        assertThrows(SqlAccessException.class, () -> executor.insertAll(INVALID_SQL, List.of(A_ROW), THING_BINDER));
    }

    private static ThingRow readRow(ResultSet resultSet) throws SQLException {
        return new ThingRow(resultSet.getString("name"), resultSet.getInt("size"));
    }

    private static void bindRow(PreparedStatement statement, ThingRow row) throws SQLException {
        statement.setString(1, row.name());
        statement.setInt(2, row.size());
    }

    private record ThingRow(String name, int size) {
    }
}
