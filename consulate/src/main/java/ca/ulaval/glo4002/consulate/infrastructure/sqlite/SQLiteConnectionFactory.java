package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class SQLiteConnectionFactory {

    private static final String JDBC_URL_PREFIX = "jdbc:sqlite:";

    private final Path databasePath;

    public SQLiteConnectionFactory(Path databasePath) {
        this.databasePath = databasePath;
    }

    public Connection openConnection() {
        Path absoluteDatabasePath = databasePath.toAbsolutePath().normalize();
        Path parentDirectory = absoluteDatabasePath.getParent();

        try {
            if (parentDirectory != null) {
                Files.createDirectories(parentDirectory);
            }
            return DriverManager.getConnection(JDBC_URL_PREFIX + absoluteDatabasePath);
        } catch (IOException | SQLException exception) {
            throw new IllegalStateException("Unable to open SQLite database connection", exception);
        }
    }
}
