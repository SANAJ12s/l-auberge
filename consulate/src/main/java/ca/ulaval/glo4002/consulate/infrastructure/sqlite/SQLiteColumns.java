package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

/**
 * Monetary values are stored as text so that their exact scale survives a
 * restart (667.20 stays 667.20).
 */
final class SQLiteColumns {

    private SQLiteColumns() {
    }

    static void setNullableInteger(PreparedStatement statement, int index, Integer value) throws SQLException {
        if (value == null) {
            statement.setNull(index, Types.INTEGER);
        } else {
            statement.setInt(index, value);
        }
    }

    static void setMoney(PreparedStatement statement, int index, BigDecimal amount) throws SQLException {
        if (amount == null) {
            statement.setNull(index, Types.VARCHAR);
        } else {
            statement.setString(index, amount.toString());
        }
    }

    static Integer getNullableInteger(ResultSet resultSet, String column) throws SQLException {
        int value = resultSet.getInt(column);
        return resultSet.wasNull() ? null : value;
    }

    static BigDecimal getMoney(ResultSet resultSet, String column) throws SQLException {
        String amount = resultSet.getString(column);
        return amount == null ? null : new BigDecimal(amount);
    }
}
