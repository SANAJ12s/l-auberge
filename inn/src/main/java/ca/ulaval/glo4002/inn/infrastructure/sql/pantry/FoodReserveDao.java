package ca.ulaval.glo4002.inn.infrastructure.sql.pantry;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import ca.ulaval.glo4002.inn.infrastructure.sql.SqlStatementExecutor;

public class FoodReserveDao {

    private static final String SELECT_ALL_SQL = "SELECT food_type, max_capacity, stocked_quantity, total_discarded,"
            + " total_overflowed FROM food_reserves ORDER BY food_type";
    private static final String DELETE_ALL_SQL = "DELETE FROM food_reserves";
    private static final String INSERT_SQL = "INSERT INTO food_reserves (food_type, max_capacity, stocked_quantity,"
            + " total_discarded, total_overflowed) VALUES (?, ?, ?, ?, ?)";

    private final SqlStatementExecutor executor;

    public FoodReserveDao(SqlStatementExecutor executor) {
        this.executor = executor;
    }

    public List<FoodReserveRow> findAll() {
        return executor.query(SELECT_ALL_SQL, FoodReserveDao::readRow);
    }

    public void deleteAll() {
        executor.update(DELETE_ALL_SQL);
    }

    public void insertAll(List<FoodReserveRow> rows) {
        executor.insertAll(INSERT_SQL, rows, FoodReserveDao::bindRow);
    }

    private static FoodReserveRow readRow(ResultSet resultSet) throws SQLException {
        return new FoodReserveRow(resultSet.getString("food_type"), resultSet.getInt("max_capacity"),
                resultSet.getInt("stocked_quantity"), resultSet.getInt("total_discarded"),
                resultSet.getInt("total_overflowed"));
    }

    private static void bindRow(PreparedStatement statement, FoodReserveRow row) throws SQLException {
        statement.setString(1, row.foodType());
        statement.setInt(2, row.maxCapacity());
        statement.setInt(3, row.stockedQuantity());
        statement.setInt(4, row.totalDiscarded());
        statement.setInt(5, row.totalOverflowed());
    }
}
