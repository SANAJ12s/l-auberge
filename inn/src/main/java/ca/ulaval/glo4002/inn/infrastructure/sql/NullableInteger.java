package ca.ulaval.glo4002.inn.infrastructure.sql;

import java.sql.ResultSet;
import java.sql.SQLException;

public final class NullableInteger {

    private NullableInteger() {
    }

    public static Integer read(ResultSet resultSet, String column) throws SQLException {
        int value = resultSet.getInt(column);
        return resultSet.wasNull() ? null : value;
    }
}
