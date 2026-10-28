package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;

import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateRepository;

/**
 * Loads a new Consulate instance for each call and saves the whole aggregate in
 * one transaction, so a failed operation never leaves a partially modified
 * aggregate behind.
 */
public class SQLiteConsulateRepository implements ConsulateRepository {

    private final SQLiteConnectionFactory connectionFactory;

    public SQLiteConsulateRepository(Path databasePath) {
        this(new SQLiteConnectionFactory(databasePath));
    }

    public SQLiteConsulateRepository(SQLiteConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
        new SQLiteDatabaseInitializer(connectionFactory).initialize();
    }

    @Override
    public Consulate getConsulate() {
        try (Connection connection = connectionFactory.openConnection()) {
            connection.setAutoCommit(false);
            try {
                Consulate consulate = new SQLiteConsulatePersistence(connection).load();
                connection.commit();
                return consulate;
            } catch (SQLException | RuntimeException exception) {
                rollback(connection, exception);
                throw exception;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to load consulate from SQLite database", exception);
        }
    }

    @Override
    public void save(Consulate consulate) {
        try (Connection connection = connectionFactory.openConnection()) {
            connection.setAutoCommit(false);
            try {
                new SQLiteConsulatePersistence(connection).save(consulate);
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                rollback(connection, exception);
                throw exception;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save consulate to SQLite database", exception);
        }
    }

    private void rollback(Connection connection, Exception initialException) {
        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            initialException.addSuppressed(rollbackException);
        }
    }
}
