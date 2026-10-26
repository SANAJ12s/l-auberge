package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import ca.ulaval.glo4002.inn.infrastructure.sql.SqlStatementExecutor;

public class SQLiteSchemaInitializer {

    private static final String SCHEMA_RESOURCE = "/sqlite/schema.sql";
    private static final String STATEMENT_SEPARATOR = ";";

    private final SqlStatementExecutor executor;

    public SQLiteSchemaInitializer(SqlStatementExecutor executor) {
        this.executor = executor;
    }

    public void initialize() {
        for (String statement : loadSchema().split(STATEMENT_SEPARATOR)) {
            if (!statement.isBlank()) {
                executor.update(statement.trim());
            }
        }
    }

    private String loadSchema() {
        try (InputStream schema = SQLiteSchemaInitializer.class.getResourceAsStream(SCHEMA_RESOURCE)) {
            if (schema == null) {
                throw new IllegalStateException("SQLite schema resource not found: " + SCHEMA_RESOURCE);
            }
            return new String(schema.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read SQLite schema", exception);
        }
    }
}
