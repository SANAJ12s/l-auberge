package ca.ulaval.glo4002.inn.infrastructure.sql.travellers;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import ca.ulaval.glo4002.inn.infrastructure.sql.NullableInteger;
import ca.ulaval.glo4002.inn.infrastructure.sql.SqlStatementExecutor;

public class StayDao {

    private static final String SELECT_ALL_SQL = "SELECT traveller_existance_number, status, reserved_at_night,"
            + " room_package, stay_duration, room_number, first_night, last_night, refusal_reason,"
            + " total_billed_amount FROM stays ORDER BY id";
    private static final String DELETE_ALL_SQL = "DELETE FROM stays";
    private static final String INSERT_SQL = "INSERT INTO stays (traveller_existance_number, status,"
            + " reserved_at_night, room_package, stay_duration, room_number, first_night, last_night,"
            + " refusal_reason, total_billed_amount) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private final SqlStatementExecutor executor;

    public StayDao(SqlStatementExecutor executor) {
        this.executor = executor;
    }

    public List<StayRow> findAll() {
        return executor.query(SELECT_ALL_SQL, StayDao::readRow);
    }

    public void deleteAll() {
        executor.update(DELETE_ALL_SQL);
    }

    public void insertAll(List<StayRow> rows) {
        executor.insertAll(INSERT_SQL, rows, StayDao::bindRow);
    }

    private static StayRow readRow(ResultSet resultSet) throws SQLException {
        return new StayRow(resultSet.getString("traveller_existance_number"), resultSet.getString("status"),
                resultSet.getInt("reserved_at_night"), resultSet.getString("room_package"),
                resultSet.getInt("stay_duration"), NullableInteger.read(resultSet, "room_number"),
                NullableInteger.read(resultSet, "first_night"), NullableInteger.read(resultSet, "last_night"),
                resultSet.getString("refusal_reason"), resultSet.getFloat("total_billed_amount"));
    }

    private static void bindRow(PreparedStatement statement, StayRow row) throws SQLException {
        statement.setString(1, row.travellerExistanceNumber());
        statement.setString(2, row.status());
        statement.setInt(3, row.reservedAtNight());
        statement.setString(4, row.roomPackage());
        statement.setInt(5, row.stayDuration());
        statement.setObject(6, row.roomNumber());
        statement.setObject(7, row.firstNight());
        statement.setObject(8, row.lastNight());
        statement.setString(9, row.refusalReason());
        statement.setFloat(10, row.totalBilledAmount());
    }
}
