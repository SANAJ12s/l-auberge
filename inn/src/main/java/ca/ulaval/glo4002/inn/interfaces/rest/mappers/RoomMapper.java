package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.Comparator;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.rooms.*;
import ca.ulaval.glo4002.inn.domain.rooms.actions.RoomConfiguration;
import ca.ulaval.glo4002.inn.domain.rooms.actions.RoomReconfiguration;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRoom;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.RoomReconfigurationRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.RoomRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers.OccupantResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.rooms.RejectedRoomsResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.rooms.RoomsResponse;

public class RoomMapper {

    public RoomConfiguration toDomain(RoomRequest request) {
        Room room = createRoom(
                request.roomNumber,
                request.atmosphere,
                request.gravity,
                request.temperature,
                request.capacity);
        return new RoomConfiguration(room);
    }

    public RoomReconfiguration toDomain(int roomNumber, RoomReconfigurationRequest request) {
        Room room = createRoom(
                roomNumber,
                request.atmosphere,
                request.gravity,
                request.temperature,
                request.capacity);
        return new RoomReconfiguration(room);
    }

    private Room createRoom(
            int roomNumber,
            String atmosphere,
            String gravity,
            String temperature,
            int capacity) {
        Ambiance ambiance = new Ambiance(
                Atmosphere.fromString(atmosphere),
                Gravity.fromString(gravity),
                Temperature.fromString(temperature));

        return new Room(new RoomNumber(roomNumber), ambiance, new RoomCapacity(capacity));
    }

    public List<RoomsResponse> toResponse(Rooms rooms) {
        List<Room> roomList = rooms.values()
                .stream()
                .sorted(Comparator.comparing(Room -> Room.getRoomNumber().roomNumber()))
                .toList();
        return roomList.stream()
                .map(this::toResponse)
                .toList();
    }

    private RoomsResponse toResponse(Room room) {
        List<OccupantResponse> occupants = room.getOccupants()
                .stream()
                .sorted(Comparator.comparing(Occupant -> Occupant.getExistanceNumber().existanceNumber()))
                .map(occupant -> new OccupantResponse(
                        occupant.getExistanceNumber().existanceNumber(),
                        occupant.getTravellerName().travellerName()))
                .toList();

        return new RoomsResponse(
                room.getRoomNumber().roomNumber(),
                room.getAmbiance().atmosphere().toString(),
                room.getAmbiance().gravity().toString(),
                room.getAmbiance().temperature().toString(),
                room.getRoomCapacity().capacity(),
                room.getRoomFreeSpaces().roomFreeSpaces(),
                occupants);
    }

    public List<RejectedRoomsResponse> toResponse(RejectedRooms rejectedRooms) {
        return rejectedRooms.stream()
                .map(this::toResponse)
                .toList();
    }

    private RejectedRoomsResponse toResponse(RejectedRoom rejectedRoom) {
        return new RejectedRoomsResponse(
                rejectedRoom.roomNumber().roomNumber(),
                rejectedRoom.operation().toString(),
                rejectedRoom.rejectedNight(),
                rejectedRoom.reason().toString()

        );
    }
}
