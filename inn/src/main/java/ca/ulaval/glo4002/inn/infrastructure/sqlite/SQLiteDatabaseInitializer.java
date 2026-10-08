package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class SQLiteDatabaseInitializer {

    private static final String SCHEMA_RESOURCE = "/sqlite/schema.sql";

    private final SQLiteConnectionFactory connectionFactory;

    public SQLiteDatabaseInitializer(SQLiteConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public void initialize() {
        try (Connection connection = connectionFactory.openConnection();
                Statement statement = connection.createStatement()) {
            executeQueries(statement, loadSchema());

        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to initialize SQLite database", exception);
        }
    }

    private void executeQueries(Statement statement, String queries) throws SQLException {
        for (String query : queries.split(";")) {
            String queryTrim = query.trim();
            statement.execute(queryTrim);
        }
    }

    private String loadSchema() {
        try (InputStream schema = SQLiteDatabaseInitializer.class.getResourceAsStream(SCHEMA_RESOURCE)) {
            if (schema == null) {
                throw new IllegalStateException("SQLite schema resource not found");
            }
            return new String(schema.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read SQLite schema", exception);
        }
    }
}
