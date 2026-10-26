package ca.ulaval.glo4002.inn.infrastructure.sql.rooms;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import ca.ulaval.glo4002.inn.infrastructure.sql.SqlStatementExecutor;

public class RoomDao {

    private static final String SELECT_ALL_SQL = "SELECT room_number, atmosphere, gravity, temperature, room_capacity"
            + " FROM rooms ORDER BY room_number";
    private static final String DELETE_ALL_SQL = "DELETE FROM rooms";
    private static final String INSERT_SQL = "INSERT INTO rooms (room_number, atmosphere, gravity, temperature,"
            + " room_capacity) VALUES (?, ?, ?, ?, ?)";

    private final SqlStatementExecutor executor;

    public RoomDao(SqlStatementExecutor executor) {
        this.executor = executor;
    }

    public List<RoomRow> findAll() {
        return executor.query(SELECT_ALL_SQL, RoomDao::readRow);
    }

    public void deleteAll() {
        executor.update(DELETE_ALL_SQL);
    }

    public void insertAll(List<RoomRow> rows) {
        executor.insertAll(INSERT_SQL, rows, RoomDao::bindRow);
    }

    private static RoomRow readRow(ResultSet resultSet) throws SQLException {
        return new RoomRow(resultSet.getInt("room_number"), resultSet.getString("atmosphere"),
                resultSet.getString("gravity"), resultSet.getString("temperature"),
                resultSet.getInt("room_capacity"));
    }

    private static void bindRow(PreparedStatement statement, RoomRow row) throws SQLException {
        statement.setInt(1, row.roomNumber());
        statement.setString(2, row.atmosphere());
        statement.setString(3, row.gravity());
        statement.setString(4, row.temperature());
        statement.setInt(5, row.roomCapacity());
    }
}
