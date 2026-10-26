package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.nio.file.Path;

import ca.ulaval.glo4002.inn.infrastructure.sql.SqlStatementExecutor;

public final class SQLiteTestDatabase {

    private static final String DATABASE_FILE_NAME = "inn.db";

    private SQLiteTestDatabase() {
    }

    public static SqlStatementExecutor initializedExecutor(Path directory) {
        Path databasePath = directory.resolve(DATABASE_FILE_NAME);
        SqlStatementExecutor executor = new SqlStatementExecutor(SQLiteDataSourceFactory.create(databasePath));
        new SQLiteSchemaInitializer(executor).initialize();
        return executor;
    }
}
