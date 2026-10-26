package ca.ulaval.glo4002.inn.infrastructure.sql.rooms;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomCapacity;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.travellers.ExistanceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.Occupant;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerName;

public class RoomsMapper {

    public Rooms toDomain(List<RoomRow> roomRows, List<OccupantRow> occupantRows) {
        Rooms rooms = new Rooms();
        for (RoomRow roomRow : roomRows) {
            Room room = toRoom(roomRow);
            occupantRows.stream()
                    .filter(occupantRow -> occupantRow.roomNumber() == roomRow.roomNumber())
                    .map(RoomsMapper::toOccupant)
                    .forEach(room::addOccupant);
            rooms.configure(room);
        }
        return rooms;
    }

    public List<RoomRow> toRoomRows(Rooms rooms) {
        return sortedRooms(rooms).map(RoomsMapper::toRoomRow).toList();
    }

    public List<OccupantRow> toOccupantRows(Rooms rooms) {
        return sortedRooms(rooms).flatMap(RoomsMapper::occupantRowsOf).toList();
    }

    private static Stream<Room> sortedRooms(Rooms rooms) {
        return rooms.values()
                .stream()
                .sorted(Comparator.comparingInt((Room room) -> room.getRoomNumber().roomNumber()));
    }

    private static Room toRoom(RoomRow row) {
        Ambiance ambiance = new Ambiance(Atmosphere.valueOf(row.atmosphere()), Gravity.valueOf(row.gravity()),
                Temperature.valueOf(row.temperature()));
        return new Room(new RoomNumber(row.roomNumber()), ambiance, new RoomCapacity(row.roomCapacity()));
    }

    private static Occupant toOccupant(OccupantRow row) {
        return new Occupant(new ExistanceNumber(row.existanceNumber()), new TravellerName(row.travellerName()));
    }

    private static RoomRow toRoomRow(Room room) {
        Ambiance ambiance = room.getAmbiance();
        return new RoomRow(room.getRoomNumber().roomNumber(), ambiance.atmosphere().name(),
                ambiance.gravity().name(), ambiance.temperature().name(), room.getRoomCapacity().capacity());
    }

    private static Stream<OccupantRow> occupantRowsOf(Room room) {
        int roomNumber = room.getRoomNumber().roomNumber();
        return room.getOccupants().stream().map(occupant -> toOccupantRow(roomNumber, occupant));
    }

    private static OccupantRow toOccupantRow(int roomNumber, Occupant occupant) {
        return new OccupantRow(roomNumber, occupant.existanceNumber().existanceNumber(),
                occupant.travellerName().travellerName());
    }
}
