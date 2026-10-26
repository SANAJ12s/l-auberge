package ca.ulaval.glo4002.inn.infrastructure.sql;

import java.sql.SQLException;

public class SqlAccessException extends RuntimeException {

    public SqlAccessException(String message, SQLException cause) {
        super(message, cause);
    }
}
