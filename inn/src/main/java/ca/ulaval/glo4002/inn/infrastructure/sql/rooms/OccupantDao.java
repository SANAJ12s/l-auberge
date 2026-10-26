package ca.ulaval.glo4002.inn.infrastructure.sql.rooms;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import ca.ulaval.glo4002.inn.infrastructure.sql.SqlStatementExecutor;

public class OccupantDao {

    private static final String SELECT_ALL_SQL = "SELECT room_number, existance_number, traveller_name FROM occupants"
            + " ORDER BY id";
    private static final String DELETE_ALL_SQL = "DELETE FROM occupants";
    private static final String INSERT_SQL = "INSERT INTO occupants (room_number, existance_number, traveller_name)"
            + " VALUES (?, ?, ?)";

    private final SqlStatementExecutor executor;

    public OccupantDao(SqlStatementExecutor executor) {
        this.executor = executor;
    }

    public List<OccupantRow> findAll() {
        return executor.query(SELECT_ALL_SQL, OccupantDao::readRow);
    }

    public void deleteAll() {
        executor.update(DELETE_ALL_SQL);
    }

    public void insertAll(List<OccupantRow> rows) {
        executor.insertAll(INSERT_SQL, rows, OccupantDao::bindRow);
    }

    private static OccupantRow readRow(ResultSet resultSet) throws SQLException {
        return new OccupantRow(resultSet.getInt("room_number"), resultSet.getString("existance_number"),
                resultSet.getString("traveller_name"));
    }

    private static void bindRow(PreparedStatement statement, OccupantRow row) throws SQLException {
        statement.setInt(1, row.roomNumber());
        statement.setString(2, row.existanceNumber());
        statement.setString(3, row.travellerName());
    }
}
