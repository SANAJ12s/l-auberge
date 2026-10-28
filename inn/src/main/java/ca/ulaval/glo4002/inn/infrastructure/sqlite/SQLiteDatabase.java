package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SQLiteDatabase {

    private final SQLiteConnectionFactory connectionFactory;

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

    public void update(String sql, Object... parameters) {
        try (Connection connection = connectionFactory.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, parameters);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to execute update on SQLite database", exception);
        }
    }

    public <T> List<T> query(String sql, RowReader<T> reader, Object... parameters) {
        List<T> rows = new ArrayList<>();
        try (Connection connection = connectionFactory.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, parameters);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    rows.add(reader.read(resultSet));
                }
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to execute query on SQLite database", exception);
        }
        return rows;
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
}
