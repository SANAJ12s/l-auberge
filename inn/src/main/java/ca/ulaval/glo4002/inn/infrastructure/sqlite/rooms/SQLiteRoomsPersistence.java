package ca.ulaval.glo4002.inn.infrastructure.sqlite.rooms;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.Occupant;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteConnectionFactory;

public class SQLiteRoomsPersistence {

    private static final int ROOMS_ID = 1;

    private static final String SELECT_ROOMS_SQL = """
            SELECT room_number, atmosphere, gravity, temperature, room_capacity
            FROM room
            WHERE rooms_id = ?
            ORDER BY room_number
            """;

    private static final String SELECT_OCCUPANTS_SQL = """
            SELECT existence_number, traveller_name
            FROM occupants
            WHERE room_id = ?
            """;

    private static final String SAVE_ROOMS_SQL = """
            INSERT INTO rooms (id)
            VALUES (?)
            ON CONFLICT(id) DO NOTHING
            """;

    private static final String SAVE_ROOM_SQL = """
            INSERT INTO room (
                room_number,
                rooms_id,
                atmosphere,
                gravity,
                temperature,
                room_capacity
            )
            VALUES (?, ?, ?, ?, ?, ?)
            """;

    private static final String SAVE_OCCUPANT_SQL = """
            INSERT INTO occupants (
                room_id,
                existence_number,
                traveller_name
            )
            VALUES (?, ?, ?)
            """;

    private static final String DELETE_ROOMS_SQL = """
            DELETE FROM room
            WHERE rooms_id = ?
            """;

    private static final String DELETE_OCCUPANTS_SQL = """
                    DELETE FROM occupants
                    WHERE room_id = ?
            """;

    private final SQLiteConnectionFactory connectionFactory;

    public SQLiteRoomsPersistence(SQLiteConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public Rooms load() {
        Rooms rooms = loadRooms();
        return rooms;
    }

    public void save(Rooms rooms) {
        saveRoomsTable();
        saveRooms(rooms);
    }

    private void saveRooms(Rooms rooms) {
        try (Connection connection = connectionFactory.openConnection()) {
            deleteRooms(connection);
            for (Room room : rooms.values()) {
                saveRoom(connection, room);
                saveOccupants(room.getOccupants(), room.getRoomNumber().roomNumber());
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save rooms in SQLite database", exception);
        }
    }

    private void saveOccupants(List<Occupant> occupants, int roomId) {
        try (Connection connection = connectionFactory.openConnection()) {
            deleteOccupants(connection, roomId);
            for (Occupant occupant : occupants) {
                saveOccupant(connection, occupant, roomId);
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save occupants in SQLite database", exception);
        }
    }

    private void saveOccupant(Connection connection, Occupant occupant, int roomId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SAVE_OCCUPANT_SQL)) {
            statement.setInt(1, roomId);
            statement.setString(2, occupant.existenceNumber().value());
            statement.setString(3, occupant.travellerName());
            statement.executeUpdate();
        }
    }

    private void deleteOccupants(Connection connection, int roomId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DELETE_OCCUPANTS_SQL)) {
            statement.setInt(1, roomId);
            statement.executeUpdate();
        }
    }

    private void saveRoom(Connection connection, Room room) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SAVE_ROOM_SQL)) {
            statement.setInt(1, room.getRoomNumber().roomNumber());
            statement.setInt(2, ROOMS_ID);
            statement.setString(3, room.getAmbiance().atmosphere().toString());
            statement.setString(4, room.getAmbiance().gravity().toString());
            statement.setString(5, room.getAmbiance().temperature().toString());
            statement.setInt(6, room.getRoomCapacity());
            statement.executeUpdate();
        }
    }

    private void deleteRooms(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DELETE_ROOMS_SQL)) {
            statement.setInt(1, ROOMS_ID);
            statement.executeUpdate();
        }
    }

    private void saveRoomsTable() {
        try (Connection connection = connectionFactory.openConnection();
                PreparedStatement statement = connection.prepareStatement(SAVE_ROOMS_SQL)) {

            statement.setInt(1, ROOMS_ID);
            statement.executeUpdate();

        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save rooms in SQLite database", exception);
        }
    }

    private Rooms loadRooms() {
        Rooms rooms = new Rooms();
        try (Connection connection = connectionFactory.openConnection();
                PreparedStatement statement = connection.prepareStatement(SELECT_ROOMS_SQL)) {

            statement.setInt(1, ROOMS_ID);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    RoomNumber roomNumber = new RoomNumber(resultSet.getInt("room_number"));
                    Ambiance ambiance = new Ambiance(
                            Atmosphere.valueOf(resultSet.getString("atmosphere")),
                            Gravity.valueOf(resultSet.getString("gravity")),
                            Temperature.valueOf(resultSet.getString("temperature")));
                    int roomCapacity = resultSet.getInt("room_capacity");
                    ArrayList<Occupant> occupants = loadOccupants(roomNumber.roomNumber());

                    rooms.put(roomNumber, new Room(roomNumber, ambiance, roomCapacity, occupants));
                }
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to load rooms from SQLite database", exception);
        }

        return rooms;
    }

    private ArrayList<Occupant> loadOccupants(int roomId) {
        ArrayList<Occupant> occupants = new ArrayList<>();

        try (Connection connection = connectionFactory.openConnection();
                PreparedStatement statement = connection.prepareStatement(SELECT_OCCUPANTS_SQL)) {

            statement.setInt(1, roomId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    ExistenceNumber existenceNumber = new ExistenceNumber(resultSet.getString("existence_number"));
                    String travellerName = resultSet.getString("traveller_name");

                    occupants.add(new Occupant(existenceNumber, travellerName));
                }
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to load occupants from SQLite database", exception);
        }

        return occupants;
    }
}
