package ca.ulaval.glo4002.inn.infrastructure.sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

public class SqlStatementExecutor {

    private final DataSource dataSource;

    public SqlStatementExecutor(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public <T> List<T> query(String sql, RowReader<T> reader) {
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            List<T> rows = new ArrayList<>();
            while (resultSet.next()) {
                rows.add(reader.read(resultSet));
            }
            return rows;
        } catch (SQLException exception) {
            throw new SqlAccessException("Unable to execute query", exception);
        }
    }

    public void update(String sql) {
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new SqlAccessException("Unable to execute update", exception);
        }
    }

    public <R> void insertAll(String sql, List<R> rows, RowBinder<R> binder) {
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            for (R row : rows) {
                binder.bind(statement, row);
                statement.executeUpdate();
            }
        } catch (SQLException exception) {
            throw new SqlAccessException("Unable to insert rows", exception);
        }
    }
}
