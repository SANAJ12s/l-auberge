package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class SQLiteDatabase {

    private final SQLiteConnectionFactory connectionFactory;
    private Connection transactionConnection;

    public SQLiteDatabase(SQLiteConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public static Integer nullableInt(ResultSet resultSet, String column) throws SQLException {
        int value = resultSet.getInt(column);
        return resultSet.wasNull() ? null : value;
    }

    public static Boolean nullableBoolean(ResultSet resultSet, String column) throws SQLException {
        boolean value = resultSet.getBoolean(column);
        return resultSet.wasNull() ? null : value;
    }

    public static <E extends Enum<E>> E nullableEnum(ResultSet resultSet, String column, Class<E> type)
            throws SQLException {
        String name = resultSet.getString(column);
        return name == null ? null : Enum.valueOf(type, name);
    }

    public void inTransaction(Runnable work) {
        inTransaction(() -> {
            work.run();
            return null;
        });
    }

    public synchronized <T> T inTransaction(Supplier<T> work) {
        if (transactionConnection != null) {
            return work.get();
        }
        try (Connection connection = connectionFactory.openConnection()) {
            connection.setAutoCommit(false);
            transactionConnection = connection;
            try {
                T result = work.get();
                connection.commit();
                return result;
            } catch (RuntimeException exception) {
                connection.rollback();
                throw exception;
            } finally {
                transactionConnection = null;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to execute transaction on SQLite database", exception);
        }
    }

    public void update(String sql, Object... parameters) {
        withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                bind(statement, parameters);
                return statement.executeUpdate();
            }
        });
    }

    public <T> List<T> query(String sql, RowReader<T> reader, Object... parameters) {
        return withConnection(connection -> {
            List<T> rows = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                bind(statement, parameters);
                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        rows.add(reader.read(resultSet));
                    }
                }
            }
            return rows;
        });
    }

    private <T> T withConnection(ConnectionWork<T> work) {
        try {
            if (transactionConnection != null) {
                return work.execute(transactionConnection);
            }
            try (Connection connection = connectionFactory.openConnection()) {
                return work.execute(connection);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to execute statement on SQLite database", exception);
        }
    }

    private static void bind(PreparedStatement statement, Object[] parameters) throws SQLException {
        for (int index = 0; index < parameters.length; index++) {
            Object parameter = parameters[index];
            statement.setObject(index + 1, parameter instanceof Enum<?> value ? value.name() : parameter);
        }
    }

    @FunctionalInterface
    public interface RowReader<T> {

        T read(ResultSet resultSet) throws SQLException;
    }

    @FunctionalInterface
    private interface ConnectionWork<T> {

        T execute(Connection connection) throws SQLException;
    }
}
