package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.inn.infrastructure.sql.SqlStatementExecutor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SQLiteDataSourceFactoryTest {

    private static final String A_MISSING_DIRECTORY_NAME = "nested";
    private static final String DATABASE_FILE_NAME = "inn.db";
    private static final String FOREIGN_KEYS_PRAGMA_SQL = "PRAGMA foreign_keys";
    private static final Integer FOREIGN_KEYS_ENABLED = 1;

    @TempDir
    private Path temporaryDirectory;

    @Test
    void givenMissingParentDirectory_whenCreate_thenParentDirectoryIsCreated() {
        Path databasePath = databasePath();

        SQLiteDataSourceFactory.create(databasePath);

        assertTrue(Files.isDirectory(databasePath.getParent()));
    }

    @Test
    void whenGetConnection_thenDatabaseFileIsCreated() throws SQLException {
        DataSource dataSource = SQLiteDataSourceFactory.create(databasePath());

        dataSource.getConnection().close();

        assertTrue(Files.exists(databasePath()));
    }

    @Test
    void whenGetConnection_thenForeignKeysAreEnforced() {
        SqlStatementExecutor executor = new SqlStatementExecutor(SQLiteDataSourceFactory.create(databasePath()));

        List<Integer> foreignKeysPragma = executor.query(FOREIGN_KEYS_PRAGMA_SQL, resultSet -> resultSet.getInt(1));

        assertEquals(List.of(FOREIGN_KEYS_ENABLED), foreignKeysPragma);
    }

    private Path databasePath() {
        return temporaryDirectory.resolve(A_MISSING_DIRECTORY_NAME).resolve(DATABASE_FILE_NAME);
    }
}
