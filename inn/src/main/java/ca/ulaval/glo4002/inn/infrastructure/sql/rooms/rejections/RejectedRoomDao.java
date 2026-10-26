package ca.ulaval.glo4002.inn.infrastructure.sql.rooms.rejections;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import ca.ulaval.glo4002.inn.infrastructure.sql.SqlStatementExecutor;

public class RejectedRoomDao {

    private static final String SELECT_ALL_SQL = "SELECT room_number, operation, reason, rejected_night"
            + " FROM rejected_rooms ORDER BY id";
    private static final String DELETE_ALL_SQL = "DELETE FROM rejected_rooms";
    private static final String INSERT_SQL = "INSERT INTO rejected_rooms (room_number, operation, reason, rejected_night)"
            + " VALUES (?, ?, ?, ?)";

    private final SqlStatementExecutor executor;

    public RejectedRoomDao(SqlStatementExecutor executor) {
        this.executor = executor;
    }

    public List<RejectedRoomRow> findAll() {
        return executor.query(SELECT_ALL_SQL, RejectedRoomDao::readRow);
    }

    public void deleteAll() {
        executor.update(DELETE_ALL_SQL);
    }

    public void insertAll(List<RejectedRoomRow> rows) {
        executor.insertAll(INSERT_SQL, rows, RejectedRoomDao::bindRow);
    }

    private static RejectedRoomRow readRow(ResultSet resultSet) throws SQLException {
        return new RejectedRoomRow(resultSet.getInt("room_number"), resultSet.getString("operation"),
                resultSet.getString("reason"), resultSet.getInt("rejected_night"));
    }

    private static void bindRow(PreparedStatement statement, RejectedRoomRow row) throws SQLException {
        statement.setInt(1, row.roomNumber());
        statement.setString(2, row.operation());
        statement.setString(3, row.reason());
        statement.setInt(4, row.rejectedNight());
    }
}
