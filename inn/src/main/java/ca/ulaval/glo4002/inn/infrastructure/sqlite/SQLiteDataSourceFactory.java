package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.sql.DataSource;

import org.sqlite.SQLiteDataSource;

public final class SQLiteDataSourceFactory {

    private static final String JDBC_URL_PREFIX = "jdbc:sqlite:";

    private SQLiteDataSourceFactory() {
    }

    public static DataSource create(Path databasePath) {
        Path absoluteDatabasePath = databasePath.toAbsolutePath().normalize();
        createParentDirectory(absoluteDatabasePath);

        SQLiteDataSource dataSource = new SQLiteDataSource();
        dataSource.setUrl(JDBC_URL_PREFIX + absoluteDatabasePath);
        dataSource.setEnforceForeignKeys(true);
        return dataSource;
    }

    private static void createParentDirectory(Path databasePath) {
        Path parentDirectory = databasePath.getParent();
        if (parentDirectory == null) {
            return;
        }
        try {
            Files.createDirectories(parentDirectory);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to create SQLite database directory", exception);
        }
    }
}
