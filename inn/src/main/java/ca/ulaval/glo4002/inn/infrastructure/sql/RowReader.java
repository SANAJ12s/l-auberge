package ca.ulaval.glo4002.inn.infrastructure.sql;

import java.sql.ResultSet;
import java.sql.SQLException;

@FunctionalInterface
public interface RowReader<T> {

    T read(ResultSet resultSet) throws SQLException;
}
