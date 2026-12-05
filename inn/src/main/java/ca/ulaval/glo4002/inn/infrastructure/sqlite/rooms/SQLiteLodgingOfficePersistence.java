package ca.ulaval.glo4002.inn.infrastructure.sqlite.rooms;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.rooms.Dormitory;
import ca.ulaval.glo4002.inn.domain.rooms.LodgingOffice;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRoom;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RoomRefusal;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.Occupant;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDatabase;

public class SQLiteLodgingOfficePersistence {

    private static final String SELECT_ROOMS_SQL = """
            SELECT room_number, atmosphere, gravity, temperature, room_capacity, cleaned_last_night
            FROM dormitory
            """;
    private static final String SELECT_OCCUPANTS_SQL = """
            SELECT existence_number, traveller_name, present, private_room
            FROM occupants
            WHERE room_number = ?
            ORDER BY id
            """;
    private static final String SELECT_REJECTED_ROOMS_SQL = """
            SELECT room_number, operation, reason, rejected_night
            FROM rejected_rooms
            ORDER BY id
            """;
    private static final String DELETE_OCCUPANTS_SQL = "DELETE FROM occupants";
    private static final String DELETE_ROOMS_SQL = "DELETE FROM dormitory";
    private static final String DELETE_REJECTED_ROOMS_SQL = "DELETE FROM rejected_rooms";
    private static final String INSERT_ROOM_SQL = """
            INSERT INTO dormitory (room_number, atmosphere, gravity, temperature, room_capacity, cleaned_last_night)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
    private static final String INSERT_OCCUPANT_SQL = """
            INSERT INTO occupants (room_number, existence_number, traveller_name, present, private_room)
            VALUES (?, ?, ?, ?, ?)
            """;
    private static final String INSERT_REJECTED_ROOM_SQL = """
            INSERT INTO rejected_rooms (room_number, operation, reason, rejected_night)
            VALUES (?, ?, ?, ?)
            """;

    private final SQLiteDatabase database;

    public SQLiteLodgingOfficePersistence(SQLiteDatabase database) {
        this.database = database;
    }

    public LodgingOffice load() {
        Dormitory dormitory = new Dormitory(database.query(SELECT_ROOMS_SQL, this::readRoom));
        RejectedRooms rejectedRooms = new RejectedRooms(
                database.query(SELECT_REJECTED_ROOMS_SQL, this::readRejectedRoom));
        return new LodgingOffice(dormitory, rejectedRooms);
    }

    public void save(LodgingOffice lodgingOffice) {
        database.update(DELETE_OCCUPANTS_SQL);
        database.update(DELETE_ROOMS_SQL);
        database.update(DELETE_REJECTED_ROOMS_SQL);
        lodgingOffice.getDormitory().getAll().forEach(this::saveRoom);
        lodgingOffice.getRejectedRooms().getAll().forEach(this::saveRejectedRoom);
    }

    private Room readRoom(ResultSet resultSet) throws SQLException {
        RoomNumber roomNumber = new RoomNumber(resultSet.getInt("room_number"));
        Requirements requirements = new Requirements(Atmosphere.valueOf(resultSet.getString("atmosphere")),
                Gravity.valueOf(resultSet.getString("gravity")),
                Temperature.valueOf(resultSet.getString("temperature")));
        List<Occupant> occupants = database.query(SELECT_OCCUPANTS_SQL, this::readOccupant, roomNumber.roomNumber());
        return new Room(roomNumber, requirements, resultSet.getInt("room_capacity"), occupants,
                SQLiteDatabase.nullableBoolean(resultSet, "cleaned_last_night"));
    }

    private Occupant readOccupant(ResultSet resultSet) throws SQLException {
        return new Occupant(new ExistenceNumber(resultSet.getString("existence_number")),
                resultSet.getString("traveller_name"), resultSet.getBoolean("present"),
                resultSet.getBoolean("private_room"));
    }

    private RejectedRoom readRejectedRoom(ResultSet resultSet) throws SQLException {
        return new RejectedRoom(new RoomNumber(resultSet.getInt("room_number")),
                Operation.valueOf(resultSet.getString("operation")), RoomRefusal.valueOf(resultSet.getString("reason")),
                resultSet.getInt("rejected_night"));
    }

    private void saveRoom(Room room) {
        int roomNumber = room.getRoomNumber().roomNumber();
        Requirements requirements = room.getAmbiance();
        database.update(INSERT_ROOM_SQL, roomNumber, requirements.atmosphere(), requirements.gravity(),
                requirements.temperature(),
                room.getRoomCapacity(), room.getCleanedLastNight());
        for (Occupant occupant : room.getOccupants()) {
            database.update(INSERT_OCCUPANT_SQL, roomNumber, occupant.existenceNumber().value(),
                    occupant.travellerName(), occupant.isPresent(), occupant.hasPrivateRoom());
        }
    }

    private void saveRejectedRoom(RejectedRoom rejectedRoom) {
        database.update(INSERT_REJECTED_ROOM_SQL, rejectedRoom.roomNumber().roomNumber(), rejectedRoom.operation(),
                rejectedRoom.reason(), rejectedRoom.rejectedNight());
    }
}
