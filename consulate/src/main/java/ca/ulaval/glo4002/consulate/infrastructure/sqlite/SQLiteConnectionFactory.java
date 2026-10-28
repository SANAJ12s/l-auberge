package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class SQLiteConnectionFactory {

    private static final String JDBC_URL_PREFIX = "jdbc:sqlite:";
    private static final String ENABLE_FOREIGN_KEYS_SQL = "PRAGMA foreign_keys = ON";

    private final Path databasePath;

    public SQLiteConnectionFactory(Path databasePath) {
        this.databasePath = databasePath;
    }

    /**
     * Opens a connection with foreign keys enforced. SQLite disables them by
     * default and the setting only applies to the connection that sets it.
     */
    public Connection openConnection() {
        Path absoluteDatabasePath = databasePath.toAbsolutePath().normalize();
        Path parentDirectory = absoluteDatabasePath.getParent();

        try {
            if (parentDirectory != null) {
                Files.createDirectories(parentDirectory);
            }
            Connection connection = DriverManager.getConnection(JDBC_URL_PREFIX + absoluteDatabasePath);
            enableForeignKeys(connection);
            return connection;
        } catch (IOException | SQLException exception) {
            throw new IllegalStateException("Unable to open SQLite database connection", exception);
        }
    }

    private void enableForeignKeys(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(ENABLE_FOREIGN_KEYS_SQL);
        } catch (SQLException exception) {
            connection.close();
            throw exception;
        }
    }
}
