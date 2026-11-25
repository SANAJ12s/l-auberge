package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class SQLiteDatabaseInitializer {

    private static final String PRIVATE_ROOM_COLUMN = "private_room";
    private static final List<String> SCHEMA_RESOURCES = List.of(
            "/sqlite/schema/inn.sql",
            "/sqlite/schema/pantry.sql",
            "/sqlite/schema/dormitory.sql",
            "/sqlite/schema/travellers.sql",
            "/sqlite/schema/staff.sql",
            "/sqlite/schema/front-desk.sql",
            "/sqlite/schema/last-night-summary.sql",
            "/sqlite/schema/amenities.sql");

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
            addPrivateRoomColumnIfMissing(statement, "occupants");
            addPrivateRoomColumnIfMissing(statement, "pending_stay_requests");
            addPrivateRoomColumnIfMissing(statement, "stays");

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Unable to initialize SQLite database",
                    exception);
        }
    }

    private void addPrivateRoomColumnIfMissing(Statement statement, String table) throws SQLException {
        try (ResultSet columns = statement.executeQuery("PRAGMA table_info(" + table + ")")) {
            while (columns.next()) {
                if (PRIVATE_ROOM_COLUMN.equals(columns.getString("name"))) {
                    return;
                }
            }
        }
        statement
                .execute("ALTER TABLE " + table + " ADD COLUMN " + PRIVATE_ROOM_COLUMN + " INTEGER NOT NULL DEFAULT 0");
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
