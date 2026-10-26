package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SQLiteDataSourceFactoryTest {

    private static final String A_MISSING_DIRECTORY_NAME = "nested";
    private static final String DATABASE_FILE_NAME = "inn.db";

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

    private Path databasePath() {
        return temporaryDirectory.resolve(A_MISSING_DIRECTORY_NAME).resolve(DATABASE_FILE_NAME);
    }
}
