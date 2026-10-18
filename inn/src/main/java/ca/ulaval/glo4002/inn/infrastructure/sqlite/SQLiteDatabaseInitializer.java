package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class SQLiteDatabaseInitializer {

    private static final List<String> SCHEMA_RESOURCES = List.of(
            "/sqlite/schema/01-pantry.sql",
            "/sqlite/schema/02-inn.sql",
            "/sqlite/schema/03-processed-orders.sql",
            "/sqlite/schema/04-food-reserves.sql",
            "/sqlite/schema/05-shipments.sql",
            "/sqlite/schema/06-subscriptions.sql",
            "/sqlite/schema/07-rooms.sql",
            "/sqlite/schema/08-room.sql",
            "/sqlite/schema/09-occupants.sql",
            "/sqlite/schema/10-rejected-rooms.sql",
            "/sqlite/schema/11-rejected-room.sql",
            "/sqlite/schema/12-travellers.sql",
            "/sqlite/schema/13-traveller.sql",
            "/sqlite/schema/14-stays.sql",
            "/sqlite/schema/15-stay.sql");

    private final SQLiteConnectionFactory connectionFactory;

    public SQLiteDatabaseInitializer(SQLiteConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public void initialize() {
        try (Connection connection = connectionFactory.openConnection();
                Statement statement = connection.createStatement()) {

            for (String schemaResource : SCHEMA_RESOURCES) {
                executeQueries(statement, loadSchema(schemaResource));
            }

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Unable to initialize SQLite database",
                    exception);
        }
    }

    private void executeQueries(Statement statement, String queries) throws SQLException {
        for (String query : queries.split(";")) {
            String queryTrim = query.trim();
            if (!queryTrim.isEmpty()) {
                statement.execute(queryTrim);
            }
        }
    }

    private String loadSchema(String schemaResource) {
        try (InputStream schema = SQLiteDatabaseInitializer.class.getResourceAsStream(schemaResource)) {

            if (schema == null) {
                throw new IllegalStateException(
                        "SQLite schema resource not found: " + schemaResource);
            }

            return new String(
                    schema.readAllBytes(),
                    StandardCharsets.UTF_8);

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to read SQLite schema",
                    exception);
        }
    }
}
