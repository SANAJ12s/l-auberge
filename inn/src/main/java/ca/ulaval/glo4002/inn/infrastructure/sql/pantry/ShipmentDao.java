package ca.ulaval.glo4002.inn.infrastructure.sql.pantry;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import ca.ulaval.glo4002.inn.infrastructure.sql.NullableInteger;
import ca.ulaval.glo4002.inn.infrastructure.sql.SqlStatementExecutor;

public class ShipmentDao {

    private static final String SELECT_ALL_SQL = "SELECT food_type, quantity, stocked_at_night, discarded_at_night"
            + " FROM shipments ORDER BY id";
    private static final String DELETE_ALL_SQL = "DELETE FROM shipments";
    private static final String INSERT_SQL = "INSERT INTO shipments (food_type, quantity, stocked_at_night,"
            + " discarded_at_night) VALUES (?, ?, ?, ?)";

    private final SqlStatementExecutor executor;

    public ShipmentDao(SqlStatementExecutor executor) {
        this.executor = executor;
    }

    public List<ShipmentRow> findAll() {
        return executor.query(SELECT_ALL_SQL, ShipmentDao::readRow);
    }

    public void deleteAll() {
        executor.update(DELETE_ALL_SQL);
    }

    public void insertAll(List<ShipmentRow> rows) {
        executor.insertAll(INSERT_SQL, rows, ShipmentDao::bindRow);
    }

    private static ShipmentRow readRow(ResultSet resultSet) throws SQLException {
        return new ShipmentRow(resultSet.getString("food_type"), resultSet.getInt("quantity"),
                resultSet.getInt("stocked_at_night"), NullableInteger.read(resultSet, "discarded_at_night"));
    }

    private static void bindRow(PreparedStatement statement, ShipmentRow row) throws SQLException {
        statement.setString(1, row.foodType());
        statement.setInt(2, row.quantity());
        statement.setInt(3, row.stockedAtNight());
        statement.setObject(4, row.discardedAtNight());
    }
}
