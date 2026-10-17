package ca.ulaval.glo4002.inn.infrastructure.sqlite.rooms.rejections;

import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomCapacity;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRoom;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.travellers.Occupant;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class SQLiteRejectedRoomsPersistence {

    private static final int REJECTED_ROOMS_ID = 1;

    private static final String SELECT_REJECTED_ROOMS_SQL = """
            SELECT room_number, operation, reason, rejected_night
            FROM rejected_room
            WHERE rejected_rooms_id = ?
            ORDER BY room_number
            """;

    private static final String SAVE_REJECTED_ROOMS_SQL = """
            INSERT INTO rejected_rooms (id)
            VALUES (?)
            ON CONFLICT(id) DO NOTHING
            """;

    private static final String SAVE_REJECTED_ROOM_SQL = """
        INSERT INTO rejected_room (
            room_number,
            rejected_rooms_id,
            operation,
            reason,
            rejected_night
        )
        VALUES (?, ?, ?, ?, ?)
        """;

    private static final String DELETE_REJECTED_ROOMS_SQL = """
            DELETE FROM rejected_room
            WHERE rejected_rooms_id = ?
            """;

    private final SQLiteConnectionFactory connectionFactory;

    public SQLiteRejectedRoomsPersistence(SQLiteConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public RejectedRooms load() {
        RejectedRooms rejectedRooms = loadRejectedRooms();
        return rejectedRooms;
    }

    public void save(RejectedRooms rejectedRooms) {
        saveRejectedRoomsTable();
        saveRejectedRooms(rejectedRooms);
    }

    private void saveRejectedRooms(RejectedRooms rejectedRooms) {
        try (Connection connection = connectionFactory.openConnection()) {
            deleteRejectedRooms(connection);
            for (RejectedRoom rejectedRoom : rejectedRooms) {
                saveRejectedRoom(connection, rejectedRoom);
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save rejected rooms in SQLite database", exception);
        }
    }

    private void saveRejectedRoom(Connection connection, RejectedRoom rejectedRoom) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SAVE_REJECTED_ROOM_SQL)) {
            statement.setInt(1, rejectedRoom.roomNumber().roomNumber());
            statement.setInt(2, REJECTED_ROOMS_ID);
            statement.setString(3, rejectedRoom.operation().toString());
            statement.setString(4, rejectedRoom.reason().toString());
            statement.setInt(5, rejectedRoom.rejectedNight());
            statement.executeUpdate();
        }
    }

    private void deleteRejectedRooms(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DELETE_REJECTED_ROOMS_SQL)) {
            statement.setInt(1, REJECTED_ROOMS_ID);
            statement.executeUpdate();
        }
    }

    private void saveRejectedRoomsTable() {
        try (Connection connection = connectionFactory.openConnection();
             PreparedStatement statement = connection.prepareStatement(SAVE_REJECTED_ROOMS_SQL)) {

            statement.setInt(1, REJECTED_ROOMS_ID);
            statement.executeUpdate();

        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save rooms in SQLite database", exception);
        }
    }

    private RejectedRooms loadRejectedRooms() {
        RejectedRooms rejectedRooms = new RejectedRooms();
        try (Connection connection = connectionFactory.openConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_REJECTED_ROOMS_SQL)) {

            statement.setInt(1, REJECTED_ROOMS_ID);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    RoomNumber roomNumber = new RoomNumber(resultSet.getInt("room_number"));
                    Operation operation = Operation.valueOf(resultSet.getString("operation"));
                    Reason reason = Reason.valueOf(resultSet.getString("reason"));
                    int rejectedNight = resultSet.getInt("rejected_night");

                    rejectedRooms.add(new RejectedRoom(roomNumber, operation, reason, rejectedNight));
                }
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to load rooms from SQLite database", exception);
        }

        return rejectedRooms;
    }

}
