package ca.ulaval.glo4002.inn.infrastructure.sql;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDataSourceFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class NullableIntegerTest {

    private static final String DATABASE_FILE_NAME = "inn.db";
    private static final String CREATE_TABLE_SQL = "CREATE TABLE things (size INTEGER)";
    private static final String INSERT_NULL_SQL = "INSERT INTO things (size) VALUES (NULL)";
    private static final String INSERT_VALUE_SQL = "INSERT INTO things (size) VALUES (12)";
    private static final String SELECT_SIZE_SQL = "SELECT size FROM things";
    private static final String SIZE_COLUMN = "size";
    private static final Integer A_SIZE = 12;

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
    void givenNullColumn_whenRead_thenReturnsNull() {
        executor.update(INSERT_NULL_SQL);

        List<Integer> sizes = sizes();

        assertNull(sizes.getFirst());
    }

    @Test
    void givenIntegerColumn_whenRead_thenReturnsTheValue() {
        executor.update(INSERT_VALUE_SQL);

        List<Integer> sizes = sizes();

        assertEquals(A_SIZE, sizes.getFirst());
    }

    private List<Integer> sizes() {
        return executor.query(SELECT_SIZE_SQL, resultSet -> NullableInteger.read(resultSet, SIZE_COLUMN));
    }
}
