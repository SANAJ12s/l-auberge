package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

import ca.ulaval.glo4002.consulate.domain.Piece;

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

    static void setMoney(PreparedStatement statement, int index, Piece piece) throws SQLException {
        if (piece == null) {
            statement.setNull(index, Types.VARCHAR);
        } else {
            statement.setString(index, piece.getAmount().toString());
        }
    }

    static Integer getNullableInteger(ResultSet resultSet, String column) throws SQLException {
        int value = resultSet.getInt(column);
        return resultSet.wasNull() ? null : value;
    }

    static Piece getMoney(ResultSet resultSet, String column) throws SQLException {
        String amount = resultSet.getString(column);
        return amount == null ? null : new Piece(new BigDecimal(amount));
    }
}
