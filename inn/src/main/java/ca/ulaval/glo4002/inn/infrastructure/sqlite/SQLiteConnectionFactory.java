package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class SQLiteConnectionFactory {

    private static final String JDBC_URL_PREFIX = "jdbc:sqlite:";
    private static final String FOREIGN_KEYS_PROPERTY = "foreign_keys";

    private final Path databasePath;
    private final Properties connectionProperties = new Properties();

    public SQLiteConnectionFactory(Path databasePath) {
        this.databasePath = databasePath;
        connectionProperties.setProperty(FOREIGN_KEYS_PROPERTY, Boolean.TRUE.toString());
    }

    public Connection openConnection() {
        Path absoluteDatabasePath = databasePath.toAbsolutePath().normalize();
        Path parentDirectory = absoluteDatabasePath.getParent();

        try {
            if (parentDirectory != null) {
                Files.createDirectories(parentDirectory);
            }
            return DriverManager.getConnection(JDBC_URL_PREFIX + absoluteDatabasePath, connectionProperties);
        } catch (IOException | SQLException exception) {
            throw new IllegalStateException("Unable to open SQLite database connection", exception);
        }
    }
}
