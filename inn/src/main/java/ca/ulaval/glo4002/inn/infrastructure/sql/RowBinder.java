package ca.ulaval.glo4002.inn.infrastructure.sql;

import java.sql.PreparedStatement;
import java.sql.SQLException;

@FunctionalInterface
public interface RowBinder<R> {

    void bind(PreparedStatement statement, R row) throws SQLException;
}
