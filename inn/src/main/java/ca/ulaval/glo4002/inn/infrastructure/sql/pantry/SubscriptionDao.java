package ca.ulaval.glo4002.inn.infrastructure.sql.pantry;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import ca.ulaval.glo4002.inn.infrastructure.sql.NullableInteger;
import ca.ulaval.glo4002.inn.infrastructure.sql.SqlStatementExecutor;

public class SubscriptionDao {

    private static final String SELECT_ALL_SQL = "SELECT name, food_type, quantity, period, status, refusal_reason,"
            + " next_delivery_night FROM subscriptions ORDER BY id";
    private static final String DELETE_ALL_SQL = "DELETE FROM subscriptions";
    private static final String INSERT_SQL = "INSERT INTO subscriptions (name, food_type, quantity, period, status,"
            + " refusal_reason, next_delivery_night) VALUES (?, ?, ?, ?, ?, ?, ?)";

    private final SqlStatementExecutor executor;

    public SubscriptionDao(SqlStatementExecutor executor) {
        this.executor = executor;
    }

    public List<SubscriptionRow> findAll() {
        return executor.query(SELECT_ALL_SQL, SubscriptionDao::readRow);
    }

    public void deleteAll() {
        executor.update(DELETE_ALL_SQL);
    }

    public void insertAll(List<SubscriptionRow> rows) {
        executor.insertAll(INSERT_SQL, rows, SubscriptionDao::bindRow);
    }

    private static SubscriptionRow readRow(ResultSet resultSet) throws SQLException {
        return new SubscriptionRow(resultSet.getString("name"), resultSet.getString("food_type"),
                resultSet.getInt("quantity"), resultSet.getInt("period"), resultSet.getString("status"),
                resultSet.getString("refusal_reason"), NullableInteger.read(resultSet, "next_delivery_night"));
    }

    private static void bindRow(PreparedStatement statement, SubscriptionRow row) throws SQLException {
        statement.setString(1, row.name());
        statement.setString(2, row.foodType());
        statement.setInt(3, row.quantity());
        statement.setInt(4, row.period());
        statement.setString(5, row.status());
        statement.setString(6, row.refusalReason());
        statement.setObject(7, row.nextDeliveryNight());
    }
}
