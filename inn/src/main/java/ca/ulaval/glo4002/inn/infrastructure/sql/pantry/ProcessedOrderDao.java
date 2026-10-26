package ca.ulaval.glo4002.inn.infrastructure.sql.pantry;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import ca.ulaval.glo4002.inn.infrastructure.sql.SqlStatementExecutor;

public class ProcessedOrderDao {

    private static final String SELECT_ALL_SQL = "SELECT food_type, quantity, ordered_at_night, delivery_night"
            + " FROM processed_orders ORDER BY id";
    private static final String DELETE_ALL_SQL = "DELETE FROM processed_orders";
    private static final String INSERT_SQL = "INSERT INTO processed_orders (food_type, quantity, ordered_at_night,"
            + " delivery_night) VALUES (?, ?, ?, ?)";

    private final SqlStatementExecutor executor;

    public ProcessedOrderDao(SqlStatementExecutor executor) {
        this.executor = executor;
    }

    public List<ProcessedOrderRow> findAll() {
        return executor.query(SELECT_ALL_SQL, ProcessedOrderDao::readRow);
    }

    public void deleteAll() {
        executor.update(DELETE_ALL_SQL);
    }

    public void insertAll(List<ProcessedOrderRow> rows) {
        executor.insertAll(INSERT_SQL, rows, ProcessedOrderDao::bindRow);
    }

    private static ProcessedOrderRow readRow(ResultSet resultSet) throws SQLException {
        return new ProcessedOrderRow(resultSet.getString("food_type"), resultSet.getInt("quantity"),
                resultSet.getInt("ordered_at_night"), resultSet.getInt("delivery_night"));
    }

    private static void bindRow(PreparedStatement statement, ProcessedOrderRow row) throws SQLException {
        statement.setString(1, row.foodType());
        statement.setInt(2, row.quantity());
        statement.setInt(3, row.orderedAtNight());
        statement.setInt(4, row.deliveryNight());
    }
}
